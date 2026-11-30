package com.fnphoto.tv;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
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
import com.google.gson.Gson;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * 标签 / 智能分类 / 媒体类型 浏览页（参考 fnOS 网页版）。
 * 通过 intent extra "mode" 区分：tags / smart / media。
 * 点击分类后用搜索接口打开对应的照片列表。
 */
public class CategoriesActivity extends FragmentActivity {
    private static final String TAG = "CategoriesActivity";
    private static final int GRID_SPAN = 4;
    private static final int PHOTO_SPAN = 6;
    private static final MediaType JSON = MediaType.parse("application/json; charset=UTF-8");

    public static final String EXTRA_MODE = "mode";
    public static final String MODE_TAGS = "tags";
    public static final String MODE_SMART = "smart";
    public static final String MODE_MEDIA = "media";

    private FnHttpApi api;
    private OkHttpClient http;
    private String token;
    private String baseUrl;
    private String mode;

    private TextView tvTitle;
    private TextView tvStatus;
    private RecyclerView recycler;
    private CardAdapter cardAdapter;
    private PhotoAdapter photoAdapter;

    private boolean photoMode = false;
    private List<Card> cards = new ArrayList<>();
    private List<FnHttpApi.GalleryPhoto> photos = new ArrayList<>();

    private static class Card {
        String title;
        String subtitle;
        String coverUrl;
        boolean magic;      // true: magic-search/do, false: search/results filter
        String filterName;  // for search
        String filterValue; // tag name / file_type / magic keyword
    }

    // 请求体模型（字段顺序即 JSON 顺序，签名与实际发送一致）
    private static class Filter {
        String filterName;
        String filterValue;
        Filter(String n, String v) { filterName = n; filterValue = v; }
    }
    private static class SearchBody {
        String keyword = "";
        List<Filter> filters;
        List<Object> antiFilters = Collections.emptyList();
        SearchBody(String fn, String fv) { filters = Collections.singletonList(new Filter(fn, fv)); }
    }
    private static class MagicBody {
        String keyword;
        List<Object> antiFilters = Collections.emptyList();
        MagicBody(String k) { keyword = k; }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        mode = getIntent().getStringExtra(EXTRA_MODE);
        if (mode == null) mode = MODE_MEDIA;

        SharedPreferences prefs = getSharedPreferences("fn_photo_prefs", Context.MODE_PRIVATE);
        baseUrl = prefs.getString("nas_url", "");
        token = prefs.getString("api_token", "");
        if (baseUrl.isEmpty() || token.isEmpty()) {
            Toast.makeText(this, "未登录", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        http = HttpClientProvider.getClient(this);
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl + "/")
                .addConverterFactory(GsonConverterFactory.create())
                .client(http)
                .build();
        api = retrofit.create(FnHttpApi.class);

        buildUi();
        loadCards();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B0C0F"));
        setContentView(root);

        tvTitle = new TextView(this);
        tvTitle.setText(titleForMode());
        tvTitle.setTextColor(Color.parseColor("#F2F4F8"));
        tvTitle.setTextSize(34);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        setLetterSpacing(tvTitle, 0.01f);
        tvTitle.setPadding(dp(64), dp(36), dp(64), 0);
        root.addView(tvTitle);

        tvStatus = new TextView(this);
        tvStatus.setText("加载中…");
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

        cardAdapter = new CardAdapter();
        photoAdapter = new PhotoAdapter();
        recycler.setAdapter(cardAdapter);
        root.addView(recycler);
    }

    private String titleForMode() {
        if (MODE_TAGS.equals(mode)) return "标签";
        if (MODE_SMART.equals(mode)) return "智能分类";
        return "媒体类型";
    }

    private void loadCards() {
        if (MODE_TAGS.equals(mode)) {
            loadTags();
        } else if (MODE_SMART.equals(mode)) {
            loadSmart();
        } else {
            loadMedia();
        }
    }

    private void loadTags() {
        String params = "offset=0&limit=-1";
        String authx = FnAuthUtils.generateAuthX("/p/api/v1/explore/tags", "GET", params);
        api.getTags(token, authx, 0, -1).enqueue(new Callback<FnHttpApi.TagListResponse>() {
            @Override
            public void onResponse(Call<FnHttpApi.TagListResponse> call, Response<FnHttpApi.TagListResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().code == 0
                        && response.body().data != null && response.body().data.list != null) {
                    cards = new ArrayList<>();
                    for (FnHttpApi.TagItem it : response.body().data.list) {
                        Card c = new Card();
                        c.title = !TextUtils.isEmpty(it.name) ? it.name : it.tagName;
                        c.subtitle = it.itemCount > 0 ? (it.itemCount + " 项") : "";
                        if (!TextUtils.isEmpty(it.posterUrl)) {
                            c.coverUrl = it.posterUrl.startsWith("http") ? it.posterUrl : baseUrl + it.posterUrl;
                        }
                        c.magic = false;
                        c.filterName = "photo_tag";
                        c.filterValue = c.title;
                        cards.add(c);
                    }
                    afterCardsLoaded(cards.isEmpty() ? "暂无标签" : (cards.size() + " 个标签"));
                } else {
                    tvStatus.setText("加载失败");
                }
            }
            @Override
            public void onFailure(Call<FnHttpApi.TagListResponse> call, Throwable t) {
                tvStatus.setText("加载失败: " + t.getMessage());
            }
        });
    }

    private void loadMedia() {
        String authx = FnAuthUtils.generateAuthX("/p/api/v1/media_category/list", "GET", null);
        api.getMediaCategories(token, authx).enqueue(new Callback<FnHttpApi.MediaCategoryListResponse>() {
            @Override
            public void onResponse(Call<FnHttpApi.MediaCategoryListResponse> call, Response<FnHttpApi.MediaCategoryListResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().code == 0
                        && response.body().data != null && response.body().data.list != null) {
                    cards = new ArrayList<>();
                    for (FnHttpApi.MediaCategoryItem it : response.body().data.list) {
                        Card c = new Card();
                        c.title = mediaName(it.category);
                        c.subtitle = it.count > 0 ? (it.count + " 项") : "";
                        if (it.id > 0 && it.uuid != null && !it.uuid.isEmpty()) {
                            c.coverUrl = baseUrl + "/p/api/v1/stream/p/t/" + it.id + "/m/" + it.uuid;
                        }
                        c.magic = false;
                        c.filterName = "file_type";
                        c.filterValue = mediaFileType(it.category);
                        cards.add(c);
                    }
                    afterCardsLoaded(cards.isEmpty() ? "暂无媒体分类" : (cards.size() + " 类"));
                } else {
                    tvStatus.setText("加载失败");
                }
            }
            @Override
            public void onFailure(Call<FnHttpApi.MediaCategoryListResponse> call, Throwable t) {
                tvStatus.setText("加载失败: " + t.getMessage());
            }
        });
    }

    private void loadSmart() {
        // 场景 + 信息 两类合并
        final List<Card> all = new ArrayList<>();
        loadSmartGroup("scene", all, () -> loadSmartGroup("information", all, () -> {
            cards = all;
            afterCardsLoaded(cards.isEmpty() ? "暂无智能分类" : (cards.size() + " 类"));
        }));
    }

    private void loadSmartGroup(final String mainCategory, final List<Card> all, final Runnable done) {
        String params = "limit=-1&mainCategory=" + mainCategory;
        String authx = FnAuthUtils.generateAuthX("/p/api/v1/ai-smart-rec/categories", "GET", params);
        api.getSmartCategories(token, authx, -1, mainCategory)
                .enqueue(new Callback<FnHttpApi.SmartCategoryListResponse>() {
                    @Override
                    public void onResponse(Call<FnHttpApi.SmartCategoryListResponse> call, Response<FnHttpApi.SmartCategoryListResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().code == 0
                                && response.body().data != null && response.body().data.list != null) {
                            for (FnHttpApi.SmartCategoryItem it : response.body().data.list) {
                                Card c = new Card();
                                c.title = it.name;
                                c.subtitle = it.itemCount > 0 ? (it.itemCount + " 项") : "";
                                if (it.poster != null && it.poster.photoId > 0 && it.poster.uuid != null) {
                                    c.coverUrl = baseUrl + "/p/api/v1/stream/p/t/" + it.poster.photoId + "/m/" + it.poster.uuid;
                                }
                                c.magic = true;
                                c.filterValue = it.name;
                                all.add(c);
                            }
                        }
                        done.run();
                    }
                    @Override
                    public void onFailure(Call<FnHttpApi.SmartCategoryListResponse> call, Throwable t) {
                        Log.e(TAG, "加载智能分类失败: " + mainCategory, t);
                        done.run();
                    }
                });
    }

    private void afterCardsLoaded(String status) {
        photoMode = false;
        recycler.setLayoutManager(new GridLayoutManager(this, GRID_SPAN));
        recycler.setAdapter(cardAdapter);
        cardAdapter.notifyDataSetChanged();
        tvStatus.setText(status);
        if (!cards.isEmpty()) recycler.post(() -> recycler.requestFocus());
    }

    private String mediaName(int category) {
        switch (category) {
            case 1: return "照片";
            case 2: return "视频";
            case 3: return "实况 / 动态照片";
            case 5: return "RAW";
            case 8: return "屏幕截图";
            default: return "其他";
        }
    }

    private String mediaFileType(int category) {
        switch (category) {
            case 1: return "photo";
            case 2: return "video";
            case 3: return "live_photo";
            case 5: return "raw";
            case 8: return "screenshot";
            default: return "photo";
        }
    }

    // ============ 打开分类照片列表 ============

    private void openCategory(Card card) {
        photoMode = true;
        tvTitle.setText(card.title != null ? card.title : titleForMode());
        tvStatus.setText("加载中…");
        photos = new ArrayList<>();
        recycler.setLayoutManager(new GridLayoutManager(this, PHOTO_SPAN));
        recycler.setAdapter(photoAdapter);
        photoAdapter.notifyDataSetChanged();

        String body;
        String path;
        if (card.magic) {
            path = "/p/api/v1/magic-search/do";
            body = new Gson().toJson(new MagicBody(card.filterValue));
        } else {
            path = "/p/api/v2/search/results";
            body = new Gson().toJson(new SearchBody(card.filterName, card.filterValue));
        }
        postJson(path, body, true);
    }

    private void postJson(final String path, final String body, final boolean replace) {
        String authx = FnAuthUtils.generateAuthX(path, "POST", body);
        Request request = new Request.Builder()
                .url(baseUrl + path)
                .post(RequestBody.create(JSON, body))
                .header("accesstoken", token)
                .header("authx", authx)
                .build();

        http.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(okhttp3.Call call, IOException e) {
                runOnUiThread(() -> tvStatus.setText("加载失败: " + e.getMessage()));
            }
            @Override
            public void onResponse(okhttp3.Call call, okhttp3.Response response) throws IOException {
                String respBody = response.body() != null ? response.body().string() : null;
                response.close();
                if (respBody == null) {
                    runOnUiThread(() -> tvStatus.setText("加载失败"));
                    return;
                }
                FnHttpApi.GalleryListResponse result = new Gson().fromJson(respBody, FnHttpApi.GalleryListResponse.class);
                runOnUiThread(() -> {
                    if (result != null && result.code == 0 && result.data != null && result.data.list != null) {
                        photos = result.data.list;
                        photoAdapter.notifyDataSetChanged();
                        tvStatus.setText(photos.size() + " 项");
                        if (!photos.isEmpty()) recycler.requestFocus();
                    } else {
                        tvStatus.setText("暂无内容");
                    }
                });
            }
        });
    }

    private void openMediaDetail(int position) {
        if (position < 0 || position >= photos.size()) return;
        List<MediaItem> items = new ArrayList<>();
        for (FnHttpApi.GalleryPhoto photo : photos) {
            String thumbUrl = null;
            String mediaUrl = null;
            if (photo.additional != null && photo.additional.thumbnail != null) {
                FnHttpApi.GalleryThumbnail th = photo.additional.thumbnail;
                thumbUrl = th.mUrl != null ? baseUrl + th.mUrl : (th.sUrl != null ? baseUrl + th.sUrl : null);
                if ("video".equals(photo.category)) {
                    mediaUrl = baseUrl + "/p/api/v1/stream/v/" + photo.id;
                } else {
                    mediaUrl = th.mUrl != null ? baseUrl + th.mUrl
                            : (th.originalUrl != null ? baseUrl + th.originalUrl : null);
                }
            }
            items.add(new MediaItem(String.valueOf(photo.id), photo.fileName, photo.category, thumbUrl, mediaUrl));
        }
        MediaListHolder.set(items);
        Intent intent = new Intent(this, MediaDetailActivity.class);
        intent.putExtra("CURRENT_INDEX", position);
        startActivity(intent);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (photoMode) {
                photoMode = false;
                tvTitle.setText(titleForMode());
                recycler.setLayoutManager(new GridLayoutManager(this, GRID_SPAN));
                recycler.setAdapter(cardAdapter);
                tvStatus.setText(cards.isEmpty() ? "暂无内容" : (cards.size() + " 类"));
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

    // ============ 分类卡片 Adapter ============

    private class CardAdapter extends RecyclerView.Adapter<CardAdapter.VH> {
        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            LinearLayout card = new LinearLayout(CategoriesActivity.this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            card.setPadding(dp(6), dp(6), dp(6), dp(10));
            card.setFocusable(true);
            card.setFocusableInTouchMode(true);
            card.setBackgroundResource(R.drawable.bg_card_media);

            ImageView cover = new ImageView(CategoriesActivity.this);
            cover.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(150)));
            cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
            cover.setBackgroundColor(Color.parseColor("#1A1B1F"));
            card.addView(cover);

            TextView title = new TextView(CategoriesActivity.this);
            title.setTextColor(Color.parseColor("#F2F4F8"));
            title.setTextSize(15);
            title.setSingleLine(true);
            title.setEllipsize(TextUtils.TruncateAt.END);
            title.setPadding(dp(4), dp(10), dp(4), 0);
            card.addView(title);

            TextView subtitle = new TextView(CategoriesActivity.this);
            subtitle.setTextColor(Color.parseColor("#A8AFBF"));
            subtitle.setTextSize(12);
            subtitle.setSingleLine(true);
            subtitle.setPadding(dp(4), dp(3), dp(4), 0);
            card.addView(subtitle);

            return new VH(card, cover, title, subtitle);
        }

        @Override
        public void onBindViewHolder(VH holder, int position) {
            Card c = cards.get(position);
            holder.title.setText(c.title);
            holder.subtitle.setText(c.subtitle);
            holder.cover.setImageDrawable(null);
            if (c.coverUrl != null) {
                holder.cover.setVisibility(View.VISIBLE);
                CachedImageLoader.loadIntoImageView(holder.cover, c.coverUrl, token);
            } else {
                // 无封面（如标签）：隐藏占位区域，卡片显示为紧凑文字块
                holder.cover.setVisibility(View.GONE);
            }
            holder.itemView.setOnClickListener(v -> {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) openCategory(cards.get(pos));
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
                this.cover = cover; this.title = title; this.subtitle = subtitle;
                item.setOnFocusChangeListener((v, hasFocus) -> v.setAlpha(hasFocus ? 1f : 0.75f));
            }
        }
    }

    // ============ 照片 Adapter ============

    private class PhotoAdapter extends RecyclerView.Adapter<PhotoAdapter.VH> {
        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            ImageView iv = new ImageView(CategoriesActivity.this);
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
            FnHttpApi.GalleryPhoto photo = photos.get(position);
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
            return photos.size();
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
