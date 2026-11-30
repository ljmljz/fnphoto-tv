package com.fnphoto.tv;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fnphoto.tv.api.FnAuthUtils;
import com.fnphoto.tv.api.FnHttpApi;
import com.fnphoto.tv.api.HttpClientProvider;
import com.fnphoto.tv.cache.CachedImageLoader;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * 共享页：参考 fnOS 网页版（/p/share/to_me）实现。
 * 三个分栏：他人共享（list_to_me）、我的共享（list_mine）、分享链接（share_link/list）。
 * 点击卡片进入该相册的照片墙。
 */
public class SharedActivity extends FragmentActivity {
    private static final String TAG = "SharedActivity";
    private static final int GRID_SPAN = 4;
    private static final int PHOTO_SPAN = 6;
    private static final int PAGE_LIMIT = 100;

    private static final int TAB_TO_ME = 0;
    private static final int TAB_MINE = 1;
    private static final int TAB_LINKS = 2;

    private FnHttpApi api;
    private String token;
    private String baseUrl;

    private TextView tvTitle;
    private TextView tvStatus;
    private TextView[] tabs;
    private RecyclerView recycler;
    private ShareCardAdapter cardAdapter;
    private AlbumPhotoAdapter photoAdapter;

    private int currentTab = TAB_TO_ME;
    private boolean albumMode = false;
    private int currentAlbumId = -1;
    private String currentAlbumName;

    private List<ShareCard> cards = new ArrayList<>();
    private List<FnHttpApi.GalleryPhoto> albumPhotos = new ArrayList<>();

    /** 统一三种共享数据的展示模型 */
    private static class ShareCard {
        int albumId;
        String title;
        String subtitle;
        String coverUrl;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        SharedPreferences prefs = getSharedPreferences("fn_photo_prefs", Context.MODE_PRIVATE);
        baseUrl = prefs.getString("nas_url", "");
        token = prefs.getString("api_token", "");

        if (baseUrl.isEmpty() || token.isEmpty()) {
            Toast.makeText(this, "未登录", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl + "/")
                .addConverterFactory(GsonConverterFactory.create())
                .client(HttpClientProvider.getClient(this))
                .build();
        api = retrofit.create(FnHttpApi.class);

        buildUi();
        selectTab(TAB_TO_ME);
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B0C0F"));

        FrameLayout.LayoutParams rootLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        setContentView(root, rootLp);

        tvTitle = new TextView(this);
        tvTitle.setText("共享");
        tvTitle.setTextColor(Color.parseColor("#F2F4F8"));
        tvTitle.setTextSize(34);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        setLetterSpacing(tvTitle, 0.01f);
        tvTitle.setPadding(dp(64), dp(36), dp(64), 0);
        root.addView(tvTitle);

        // 分栏
        LinearLayout tabRow = new LinearLayout(this);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams tabRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tabRowLp.leftMargin = dp(56);
        tabRowLp.topMargin = dp(14);
        tabRow.setLayoutParams(tabRowLp);
        String[] names = {"他人共享", "我的共享", "分享链接"};
        tabs = new TextView[names.length];
        for (int i = 0; i < names.length; i++) {
            final int idx = i;
            TextView t = new TextView(this);
            t.setText(names[i]);
            t.setTextSize(16);
            t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            t.setPadding(dp(18), dp(8), dp(18), dp(8));
            t.setBackgroundResource(R.drawable.bg_pill);
            t.setFocusable(true);
            t.setFocusableInTouchMode(true);
            t.setOnClickListener(v -> selectTab(idx));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(12);
            t.setLayoutParams(lp);
            tabs[i] = t;
            tabRow.addView(t);
        }
        root.addView(tabRow);

        tvStatus = new TextView(this);
        tvStatus.setText("");
        tvStatus.setTextColor(Color.parseColor("#A8AFBF"));
        tvStatus.setTextSize(13);
        tvStatus.setPadding(dp(72), dp(12), dp(64), dp(4));
        root.addView(tvStatus);

        recycler = new RecyclerView(this);
        LinearLayout.LayoutParams gridLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        recycler.setLayoutParams(gridLp);
        recycler.setClipToPadding(false);
        recycler.setPadding(dp(48), dp(8), dp(48), dp(40));
        recycler.setLayoutManager(new GridLayoutManager(this, GRID_SPAN));

        cardAdapter = new ShareCardAdapter();
        photoAdapter = new AlbumPhotoAdapter();
        recycler.setAdapter(cardAdapter);
        root.addView(recycler);
    }

    private void selectTab(int idx) {
        currentTab = idx;
        albumMode = false;
        currentAlbumId = -1;
        updateTabStyles();
        recycler.setLayoutManager(new GridLayoutManager(this, GRID_SPAN));
        recycler.setAdapter(cardAdapter);
        loadCurrentTab();
    }

    private void updateTabStyles() {
        for (int i = 0; i < tabs.length; i++) {
            boolean active = i == currentTab;
            tabs[i].setTextColor(Color.parseColor(active ? "#0B0C0F" : "#F2F4F8"));
            tabs[i].setBackgroundColor(Color.parseColor(active ? "#F2F4F8" : "#00000000"));
        }
    }

    private void loadCurrentTab() {
        tvStatus.setText("加载中…");
        cards = new ArrayList<>();
        cardAdapter.notifyDataSetChanged();

        if (currentTab == TAB_LINKS) {
            loadShareLinks();
        } else {
            loadAlbumGrants(currentTab == TAB_TO_ME);
        }
    }

    private void loadAlbumGrants(final boolean toMe) {
        String params = "offset=0&limit=1000&sort_by=share_mod_time&sort_direction=desc";
        String path = toMe ? "/p/api/v1/album_grant/list_to_me" : "/p/api/v1/album_grant/list_mine";
        String authx = FnAuthUtils.generateAuthX(path, "GET", params);

        Callback<FnHttpApi.AlbumGrantListResponse> cb = new Callback<FnHttpApi.AlbumGrantListResponse>() {
            @Override
            public void onResponse(Call<FnHttpApi.AlbumGrantListResponse> call,
                                   Response<FnHttpApi.AlbumGrantListResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().code == 0 && response.body().data != null
                        && response.body().data.list != null) {
                    cards = convertGrants(response.body().data.list);
                    cardAdapter.notifyDataSetChanged();
                    tvStatus.setText(cards.isEmpty() ? "暂无共享相册" : (cards.size() + " 个共享相册"));
                    focusFirst();
                } else {
                    tvStatus.setText("加载失败");
                }
            }

            @Override
            public void onFailure(Call<FnHttpApi.AlbumGrantListResponse> call, Throwable t) {
                Log.e(TAG, "加载共享相册失败", t);
                tvStatus.setText("加载失败: " + t.getMessage());
            }
        };

        if (toMe) {
            api.getSharedToMe(token, authx, 0, 1000, "share_mod_time", "desc").enqueue(cb);
        } else {
            api.getSharedMine(token, authx, 0, 1000, "share_mod_time", "desc").enqueue(cb);
        }
    }

    private void loadShareLinks() {
        String authx = FnAuthUtils.generateAuthX("/p/api/v1/share_link/list", "GET", null);
        api.getShareLinks(token, authx).enqueue(new Callback<FnHttpApi.ShareLinkListResponse>() {
            @Override
            public void onResponse(Call<FnHttpApi.ShareLinkListResponse> call,
                                   Response<FnHttpApi.ShareLinkListResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().code == 0 && response.body().data != null
                        && response.body().data.list != null) {
                    cards = convertLinks(response.body().data.list);
                    cardAdapter.notifyDataSetChanged();
                    tvStatus.setText(cards.isEmpty() ? "暂无分享链接" : (cards.size() + " 个分享链接"));
                    focusFirst();
                } else {
                    tvStatus.setText("加载失败");
                }
            }

            @Override
            public void onFailure(Call<FnHttpApi.ShareLinkListResponse> call, Throwable t) {
                Log.e(TAG, "加载分享链接失败", t);
                tvStatus.setText("加载失败: " + t.getMessage());
            }
        });
    }

    private List<ShareCard> convertGrants(List<FnHttpApi.AlbumGrantItem> list) {
        List<ShareCard> out = new ArrayList<>();
        for (FnHttpApi.AlbumGrantItem it : list) {
            ShareCard c = new ShareCard();
            c.albumId = it.albumId;
            c.title = !isEmpty(it.albumName) ? it.albumName : (!isEmpty(it.name) ? it.name : "共享相册");
            c.coverUrl = coverUrl(it.coverId, it.coverUUID, it.coverUrl);
            String counts = countsText(it.photoCount, it.videoCount);
            if (!isEmpty(it.ownerName)) {
                counts = counts.isEmpty() ? ("来自 " + it.ownerName) : (counts + " · 来自 " + it.ownerName);
            }
            c.subtitle = counts;
            out.add(c);
        }
        return out;
    }

    private List<ShareCard> convertLinks(List<FnHttpApi.ShareLinkItem> list) {
        List<ShareCard> out = new ArrayList<>();
        for (FnHttpApi.ShareLinkItem it : list) {
            ShareCard c = new ShareCard();
            c.albumId = it.albumId;
            c.title = !isEmpty(it.name) ? it.name : "分享链接";
            c.coverUrl = coverUrl(it.coverId, it.coverUUID, null);
            StringBuilder sb = new StringBuilder(countsText(it.photoCount, it.videoCount));
            if (!isEmpty(it.password)) {
                if (sb.length() > 0) sb.append(" · ");
                sb.append("有密码");
            }
            if (it.validTo > 0) {
                if (sb.length() > 0) sb.append(" · ");
                sb.append("有效期至 ").append(formatDate(it.validTo));
            }
            c.subtitle = sb.toString();
            out.add(c);
        }
        return out;
    }

    private String coverUrl(int coverId, String coverUUID, String coverUrl) {
        if (coverId > 0 && !isEmpty(coverUUID)) {
            return baseUrl + "/p/api/v1/stream/p/t/" + coverId + "/m/" + coverUUID;
        }
        if (!isEmpty(coverUrl)) {
            return coverUrl.startsWith("http") ? coverUrl : baseUrl + coverUrl;
        }
        return null;
    }

    private String countsText(int photoCount, int videoCount) {
        StringBuilder sb = new StringBuilder();
        if (photoCount > 0) sb.append(photoCount).append(" 张照片");
        if (videoCount > 0) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append(videoCount).append(" 个视频");
        }
        return sb.toString();
    }

    private String formatDate(long epochSeconds) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(new Date(epochSeconds * 1000L));
        } catch (Exception e) {
            return "";
        }
    }

    private boolean isEmpty(String s) {
        return s == null || s.isEmpty();
    }

    private void focusFirst() {
        if (recycler.getAdapter() != null && recycler.getAdapter().getItemCount() > 0) {
            recycler.post(() -> recycler.requestFocus());
        }
    }

    // ============ 打开相册照片墙 ============

    private void openAlbum(ShareCard card) {
        if (card.albumId <= 0) {
            Toast.makeText(this, "无法打开该共享", Toast.LENGTH_SHORT).show();
            return;
        }
        albumMode = true;
        currentAlbumId = card.albumId;
        currentAlbumName = card.title;
        tvTitle.setText(card.title != null ? card.title : "共享");
        tvStatus.setText("加载中…");
        albumPhotos = new ArrayList<>();
        recycler.setLayoutManager(new GridLayoutManager(this, PHOTO_SPAN));
        recycler.setAdapter(photoAdapter);
        photoAdapter.notifyDataSetChanged();
        loadAlbumPhotosPage(0);
    }

    private void loadAlbumPhotosPage(final int offset) {
        String params = "album_id=" + currentAlbumId + "&sort_by=date_time&sort_direction=desc"
                + "&offset=" + offset + "&limit=" + PAGE_LIMIT;
        String authx = FnAuthUtils.generateAuthX("/p/api/v1/album/photos", "GET", params);

        api.getAlbumPhotos(token, authx, currentAlbumId, "date_time", "desc", offset, PAGE_LIMIT)
                .enqueue(new Callback<FnHttpApi.GalleryListResponse>() {
                    @Override
                    public void onResponse(Call<FnHttpApi.GalleryListResponse> call,
                                           Response<FnHttpApi.GalleryListResponse> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().code == 0 && response.body().data != null
                                && response.body().data.list != null) {
                            List<FnHttpApi.GalleryPhoto> page = response.body().data.list;
                            albumPhotos.addAll(page);
                            photoAdapter.notifyDataSetChanged();
                            tvStatus.setText(albumPhotos.size() + " 项");
                            if (page.size() >= PAGE_LIMIT) {
                                loadAlbumPhotosPage(offset + PAGE_LIMIT);
                            } else {
                                focusFirst();
                            }
                        } else {
                            tvStatus.setText("加载失败");
                        }
                    }

                    @Override
                    public void onFailure(Call<FnHttpApi.GalleryListResponse> call, Throwable t) {
                        Log.e(TAG, "加载相册照片失败", t);
                        tvStatus.setText("加载失败: " + t.getMessage());
                    }
                });
    }

    private void openMediaDetail(int position) {
        if (position < 0 || position >= albumPhotos.size()) return;
        List<MediaItem> items = new ArrayList<>();
        for (FnHttpApi.GalleryPhoto photo : albumPhotos) {
            String thumbUrl = null;
            String mediaUrl = null;
            if (photo.additional != null && photo.additional.thumbnail != null) {
                FnHttpApi.GalleryThumbnail th = photo.additional.thumbnail;
                thumbUrl = th.mUrl != null ? baseUrl + th.mUrl
                        : (th.sUrl != null ? baseUrl + th.sUrl : null);
                if ("video".equals(photo.category)) {
                    mediaUrl = baseUrl + "/p/api/v1/stream/v/" + photo.id;
                } else {
                    mediaUrl = th.mUrl != null ? baseUrl + th.mUrl
                            : (th.originalUrl != null ? baseUrl + th.originalUrl : null);
                }
            }
            items.add(new MediaItem(String.valueOf(photo.id), photo.fileName, photo.category,
                    thumbUrl, mediaUrl));
        }
        MediaListHolder.set(items);
        Intent intent = new Intent(this, MediaDetailActivity.class);
        intent.putExtra("CURRENT_INDEX", position);
        startActivity(intent);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (albumMode) {
                albumMode = false;
                currentAlbumId = -1;
                tvTitle.setText("共享");
                recycler.setLayoutManager(new GridLayoutManager(this, GRID_SPAN));
                recycler.setAdapter(cardAdapter);
                loadCurrentTab();
                return true;
            }
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void setLetterSpacing(TextView tv, float spacing) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            tv.setLetterSpacing(spacing);
        }
    }

    // ============ 共享卡片 Adapter ============

    private class ShareCardAdapter extends RecyclerView.Adapter<ShareCardAdapter.VH> {
        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            LinearLayout card = new LinearLayout(SharedActivity.this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            card.setPadding(dp(6), dp(6), dp(6), dp(10));
            card.setFocusable(true);
            card.setFocusableInTouchMode(true);
            card.setBackgroundResource(R.drawable.bg_card_media);

            ImageView cover = new ImageView(SharedActivity.this);
            LinearLayout.LayoutParams coverLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(150));
            cover.setLayoutParams(coverLp);
            cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
            cover.setBackgroundColor(Color.parseColor("#1A1B1F"));
            card.addView(cover);

            TextView title = new TextView(SharedActivity.this);
            title.setTextColor(Color.parseColor("#F2F4F8"));
            title.setTextSize(15);
            title.setSingleLine(true);
            title.setEllipsize(TextUtils.TruncateAt.END);
            title.setPadding(dp(4), dp(10), dp(4), 0);
            card.addView(title);

            TextView subtitle = new TextView(SharedActivity.this);
            subtitle.setTextColor(Color.parseColor("#A8AFBF"));
            subtitle.setTextSize(12);
            subtitle.setSingleLine(true);
            subtitle.setEllipsize(TextUtils.TruncateAt.END);
            subtitle.setPadding(dp(4), dp(3), dp(4), 0);
            card.addView(subtitle);

            return new VH(card, cover, title, subtitle);
        }

        @Override
        public void onBindViewHolder(VH holder, int position) {
            ShareCard c = cards.get(position);
            holder.title.setText(c.title);
            holder.subtitle.setText(c.subtitle);
            holder.cover.setImageDrawable(null);
            if (c.coverUrl != null) {
                CachedImageLoader.loadIntoImageView(holder.cover, c.coverUrl, token);
            }
            holder.itemView.setOnClickListener(v -> {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) openAlbum(cards.get(pos));
            });
        }

        @Override
        public int getItemCount() {
            return cards.size();
        }

        class VH extends RecyclerView.ViewHolder {
            ImageView cover;
            TextView title;
            TextView subtitle;

            VH(View item, ImageView cover, TextView title, TextView subtitle) {
                super(item);
                this.cover = cover;
                this.title = title;
                this.subtitle = subtitle;
                item.setOnFocusChangeListener((v, hasFocus) -> v.setAlpha(hasFocus ? 1f : 0.75f));
            }
        }
    }

    // ============ 相册照片 Adapter ============

    private class AlbumPhotoAdapter extends RecyclerView.Adapter<AlbumPhotoAdapter.VH> {
        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            ImageView iv = new ImageView(SharedActivity.this);
            iv.setLayoutParams(new ViewGroup.LayoutParams(dp(200), dp(150)));
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setPadding(dp(4), dp(4), dp(4), dp(4));
            iv.setBackgroundColor(Color.parseColor("#1A1B1F"));
            iv.setFocusable(true);
            iv.setFocusableInTouchMode(true);
            return new VH(iv);
        }

        @Override
        public void onBindViewHolder(VH holder, int position) {
            FnHttpApi.GalleryPhoto photo = albumPhotos.get(position);
            holder.iv.setImageDrawable(null);
            String url = null;
            if (photo.additional != null && photo.additional.thumbnail != null) {
                String path = photo.additional.thumbnail.mUrl;
                if (path == null) path = photo.additional.thumbnail.sUrl;
                if (path != null) url = path.startsWith("http") ? path : baseUrl + path;
            }
            if (url != null) {
                CachedImageLoader.loadIntoImageView(holder.iv, url, token);
            }
            holder.iv.setOnClickListener(v -> {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) openMediaDetail(pos);
            });
        }

        @Override
        public int getItemCount() {
            return albumPhotos.size();
        }

        class VH extends RecyclerView.ViewHolder {
            ImageView iv;
            VH(ImageView item) {
                super(item);
                iv = item;
                item.setOnFocusChangeListener((v, hasFocus) -> v.setAlpha(hasFocus ? 1f : 0.78f));
            }
        }
    }
}
