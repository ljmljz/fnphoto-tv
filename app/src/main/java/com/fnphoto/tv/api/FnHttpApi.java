package com.fnphoto.tv.api;

import retrofit2.Call;
import retrofit2.http.*;
import java.util.List;
import java.util.Map;

/**
 * 飞牛NAS相册系统 HTTP API 接口
 * 所有接口都需要 token + authx 签名认证
 * 
 * 认证头格式:
 *   accesstoken: <登录token>
 *   authx: nonce=<随机数>&timestamp=<时间戳>&sign=<HMAC-SHA256签名>
 */
public interface FnHttpApi {
    
    // ==================== 基础相册接口 ====================
    
    /**
     * 获取相册列表
     * GET /api/v1/photos/albums
     */
    @GET("/p/api/v1/album/list")
    Call<AlbumListResponse> getAlbums(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Query("sort_direction") String sortDirection,
        @Query("sort_by") String sortBy,
        @Query("offset") int offset,
        @Query("limit") int limit
    );
    
    /**
     * 获取相册内的照片列表
     * GET /p/api/v1/album/photos?album_id=X&sort_by=date_time&sort_direction=desc&offset=0&limit=35
     */
    @GET("/p/api/v1/album/photos")
    Call<GalleryListResponse> getAlbumPhotos(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Query("album_id") int albumId,
        @Query("sort_by") String sortBy,
        @Query("sort_direction") String sortDirection,
        @Query("offset") int offset,
        @Query("limit") int limit
    );

    // ==================== 共享接口 ====================

    /**
     * 他人共享给我的相册
     * GET /p/api/v1/album_grant/list_to_me
     */
    @GET("/p/api/v1/album_grant/list_to_me")
    Call<AlbumGrantListResponse> getSharedToMe(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Query("offset") int offset,
        @Query("limit") int limit,
        @Query("sort_by") String sortBy,
        @Query("sort_direction") String sortDirection
    );

    /**
     * 我共享出去的相册
     * GET /p/api/v1/album_grant/list_mine
     */
    @GET("/p/api/v1/album_grant/list_mine")
    Call<AlbumGrantListResponse> getSharedMine(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Query("offset") int offset,
        @Query("limit") int limit,
        @Query("sort_by") String sortBy,
        @Query("sort_direction") String sortDirection
    );

    /**
     * 分享链接列表
     * GET /p/api/v1/share_link/list
     */
    @GET("/p/api/v1/share_link/list")
    Call<ShareLinkListResponse> getShareLinks(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx
    );

    // ==================== 标签 / 智能分类 / 媒体类型 ====================

    /**
     * 标签列表（含封面/数量，网页版标签页使用）
     * GET /p/api/v1/explore/tags?offset=0&limit=-1
     */
    @GET("/p/api/v1/explore/tags")
    Call<TagListResponse> getTags(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Query("offset") int offset,
        @Query("limit") int limit
    );

    /**
     * 媒体类型列表
     * GET /p/api/v1/media_category/list
     */
    @GET("/p/api/v1/media_category/list")
    Call<MediaCategoryListResponse> getMediaCategories(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx
    );

    /**
     * 智能分类（场景 / 信息）
     * GET /p/api/v1/ai-smart-rec/categories?limit=-1&mainCategory=scene
     */
    @GET("/p/api/v1/ai-smart-rec/categories")
    Call<SmartCategoryListResponse> getSmartCategories(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Query("limit") int limit,
        @Query("mainCategory") String mainCategory
    );
    
    // ==================== 上传相关接口 ====================
    
    /**
     * 获取照片上传临时文件夹路径
     * GET /p/api/v2/photo/upload/path
     * 用于获取服务器端临时存储路径
     */
    @GET("/p/api/v2/photo/upload/path")
    Call<UploadPathResponse> getUploadPath(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx
    );
    
    /**
     * 获取支持的文件类型列表
     * GET /p/api/v1/photo/support/list
     * 返回服务器支持上传的照片/视频格式
     */
    @GET("/p/api/v1/photo/support/list")
    Call<SupportTypeResponse> getSupportedTypes(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx
    );
    
    // ==================== 存储管理接口 ====================
    
    /**
     * 存储管理信息
     * GET /p/api/v1/server/folder_manage
     * 获取NAS存储空间使用情况、文件夹管理等
     */
    @GET("/p/api/v1/server/folder_manage")
    Call<StorageResponse> getStorageInfo(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx
    );
    
    /**
     * 管理的文件夹视图
     * GET /p/api/v1/photo/folder/list
     * 获取相册系统管理的文件夹列表
     */
    @GET("/p/api/v1/photo/folder/list")
    Call<FolderListResponse> getManagedFolders(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Query("desc") Boolean desc,
        @Query("orderBy") Integer orderBy
    );
    
    /**
     * 获取子文件夹列表
     * GET /p/api/v1/folder_view/getFolderList
     * 获取指定文件夹下的子文件夹列表
     */
    @GET("/p/api/v1/folder_view/getFolderList")
    Call<SubFolderListResponse> getSubFolders(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Query("folderPath") String folderPath,
        @Query("desc") Boolean desc,
        @Query("orderBy") Integer orderBy
    );

    /**
     * 获取文件列表
     * GET /p/api/v1/folder_view/getFileList
     * 获取指定文件夹下的媒体文件列表
     */
    @GET("/p/api/v1/folder_view/getFileList")
    Call<FolderFileListResponse> getFolderFiles(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Query("folderPath") String folderPath,
        @Query("desc") Boolean desc,
        @Query("orderBy") Integer orderBy,
        @Query("limit") int limit,
        @Query("offset") int offset
    );

    // ==================== 用户系统接口 ====================
    
    /**
     * 获取所有用户列表
     * GET /p/api/v1/server/users_all
     * 管理员权限：获取系统所有用户信息
     */
    @GET("/p/api/v1/server/users_all")
    Call<UsersResponse> getAllUsers(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx
    );
    
    /**
     * 当前用户信息
     * GET /p/api/v1/user/info
     * 获取登录用户的详细信息
     */
    @GET("/p/api/v1/user/info")
    Call<UserInfoResponse> getUserInfo(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx
    );
    
    /**
     * 系统信息
     * GET /p/api/v1/server/sys_info
     * 获取NAS系统信息（版本、硬件等）
     */
    @GET("/p/api/v1/server/sys_info")
    Call<SysInfoResponse> getSystemInfo(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx
    );
    
    // ==================== 相册统计接口 ====================
    
    /**
     * 相册统计信息
     * GET /p/api/v1/user_photo/stat
     * 获取用户相册统计数据（照片数、视频数、占用空间等）
     */
    @GET("/p/api/v1/user_photo/stat")
    Call<PhotoStatsResponse> getPhotoStats(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx
    );
    
    /**
     * 相册应用版本
     * GET /p/api/v1/app/version
     * 获取相册应用的版本信息
     */
    @GET("/p/api/v1/app/version")
    Call<AppVersionResponse> getAppVersion(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx
    );
    
    // ==================== 搜索接口 ====================

    /**
     * 搜索照片
     * GET /p/api/v1/photo/search
     */
    @GET("/p/api/v1/photo/search")
    Call<GalleryListResponse> searchPhotos(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Query("keyword") String keyword,
        @Query("limit") int limit,
        @Query("offset") int offset
    );

    // ==================== 人物识别接口 ====================

    /**
     * 获取人物列表
     * GET /p/api/v1/ai-person/list?getAll=true&limit=-1&orderBy=0
     */
    @GET("/p/api/v1/ai-person/list")
    Call<PersonListResponse> getPersonList(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Query("getAll") Boolean getAll,
        @Query("limit") int limit,
        @Query("orderBy") int orderBy
    );

    /**
     * 获取人物时间线
     * GET /p/api/v1/ai-person/photoLibrary/timeLine?id={personId}
     */
    @GET("/p/api/v1/ai-person/photoLibrary/timeLine")
    Call<PersonTimelineResponse> getPersonTimeline(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Query("id") int personId
    );

    /**
     * 获取人物某天的照片列表
     * GET /p/api/v1/ai-person/photoLibrary/list
     */
    @GET("/p/api/v1/ai-person/photoLibrary/list")
    Call<GalleryListResponse> getPersonPhotos(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Query("personId") int personId,
        @Query("start_time") String startTime,
        @Query("end_time") String endTime,
        @Query("limit") int limit,
        @Query("offset") int offset,
        @Query("album_id") int albumId,
        @Query("startTime") String altStartTime,
        @Query("endTime") String altEndTime
    );

    // ==================== 收藏接口 ====================

    /**
     * 收藏/取消收藏照片
     * POST /p/api/v1/photo/collect
     */
    @FormUrlEncoded
    @POST("/p/api/v1/photo/collect")
    Call<BaseResponse> toggleCollect(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Field("id") int photoId,
        @Field("collect") int collect
    );

    /**
     * 获取收藏列表
     * GET /p/api/v1/photo/collect/list
     */
    @GET("/p/api/v1/photo/collect/list")
    Call<GalleryListResponse> getCollectList(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Query("limit") int limit,
        @Query("offset") int offset
    );

    /**
     * 获取最近添加的照片
     * GET /p/api/v1/gallery/recent
     */
    @GET("/p/api/v1/gallery/recent")
    Call<GalleryListResponse> getRecentPhotos(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Query("limit") int limit,
        @Query("offset") int offset
    );

    /**
     * 最近添加时间线
     * GET /p/api/v1/explore/recent_timeline
     */
    @GET("/p/api/v1/explore/recent_timeline")
    Call<TimelineResponse> getRecentTimeline(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx
    );

    /**
     * 获取单张照片详情
     * GET /p/api/v1/photo/detail/{id}
     */
    @GET("/p/api/v1/photo/detail/{id}")
    Call<PhotoDetailResponse> getPhotoDetail(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Path("id") int photoId
    );

    /**
     * 获取地点列表
     * GET /p/api/v1/explore/geos?offset=0&limit=-1
     */
    @GET("/p/api/v1/explore/geos")
    Call<GeoListResponse> getGeos(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Query("offset") int offset,
        @Query("limit") int limit
    );

    /**
     * 获取地点下的照片
     * POST /p/api/v1/search/results
     * 通过 search/results 接口按地理位置筛选
     */
    @POST("/p/api/v1/search/results")
    @Headers("Content-Type: application/json; charset=UTF-8")
    Call<SearchResultsResponse> searchGeoPhotos(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Body okhttp3.RequestBody body
    );

    // ==================== 时间线和智能相册接口 ====================
    
    /**
     * 照片时间线
     * GET /p/api/v1/gallery/timeline
     * 按时间维度聚合照片，生成时间线视图
     */
    @GET("/p/api/v1/gallery/timeline")
    Call<TimelineResponse> getTimeline(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Query("is_collect") Integer isCollect
    );
    
    /**
     * 按时间范围获取照片列表
     * GET /p/api/v1/gallery/getList
     * 请求参数: start_time, end_time, limit, offset, mode
     */
    @GET("/p/api/v1/gallery/getList")
    Call<GalleryListResponse> getPhotosByTimeRange(
        @Header("accesstoken") String accesstoken,
        @Header("authx") String authx,
        @Query("start_time") String startTime,
        @Query("end_time") String endTime,
        @Query("limit") int limit,
        @Query("offset") int offset,
        @Query("mode") String mode
    );
    
    // ==================== 数据模型类 ====================
    
    /**
     * 通用响应基类
     */
    class BaseResponse {
        public int errno;      // 错误码，0表示成功
        public String result;  // 结果状态: succ/fail
    }
    
    // 相册相关
    class AlbumListResponse {
        public int code;
        public String msg;
        public AlbumListData data;
    }

    class AlbumListData {
        public List<NewAlbum> list;
    }

    class NewAlbum {
        public int albumId;
        public String albumName;
        public String source;
        public int photoCount;
        public int videoCount;
        public String posterUrl;
        public String posterImgUrl;
        public String startDateTime;
        public String endDateTime;
        public int shared;
        public int ownerId;
    }

    // ==================== 共享相册 / 分享链接 ====================

    class AlbumGrantListResponse {
        public int code;
        public String msg;
        public AlbumGrantListData data;
    }

    class AlbumGrantListData {
        public List<AlbumGrantItem> list;
    }

    class AlbumGrantItem {
        public int albumId;
        public String albumName;
        public String name;
        public int coverId;
        public String coverUUID;
        public String coverUrl;
        public int photoCount;
        public int videoCount;
        public String ownerName;
        public String shareModTime;
        public long expireTime;
        public long validTo;
        public int albumCategory;
        public int category;
        public int permission;
        public int shared;
    }

    class ShareLinkListResponse {
        public int code;
        public String msg;
        public ShareLinkListData data;
    }

    class ShareLinkListData {
        public List<ShareLinkItem> list;
    }

    class ShareLinkItem {
        public long id;
        public String name;
        public String taskId;
        public int owner;
        public int albumId;
        public String password;
        public long validTo;
        public String url;
        public int coverId;
        public String coverUUID;
        public int status;
        public int photoCount;
        public int videoCount;
        public int albumCategory;
        public int displayType;
    }

    // ==================== 标签 / 媒体类型 / 智能分类 ====================

    class TagListResponse {
        public int code;
        public String msg;
        public TagListData data;
    }

    class TagListData {
        public List<TagItem> list;
    }

    class TagItem {
        public int id;
        public String tagName;
        public String name;
        public int itemCount;
        public String posterUrl;
    }

    class MediaCategoryListResponse {
        public int code;
        public String msg;
        public MediaCategoryListData data;
    }

    class MediaCategoryListData {
        public List<MediaCategoryItem> list;
    }

    class MediaCategoryItem {
        public int id;
        public int category;
        public String uuid;
        public int count;
    }

    class SmartCategoryListResponse {
        public int code;
        public String msg;
        public SmartCategoryListData data;
    }

    class SmartCategoryListData {
        public List<SmartCategoryItem> list;
    }

    class SmartCategoryItem {
        public String name;
        public int itemCount;
        public SmartPoster poster;
    }

    class SmartPoster {
        public int photoId;
        public String uuid;
    }
    
    // 照片列表
    class PhotoListResponse extends BaseResponse {
        public PhotoListData data;
    }
    
    class PhotoListData {
        public List<Photo> photos;
        public int total;        // 总数量
        public boolean hasMore;    // 是否有更多
    }
    
    class Photo {
        public String id;          // 照片ID
        public String name;        // 文件名
        public String thumb;       // 缩略图URL
        public String url;         // 原图URL
        public long size;          // 文件大小
        public long createTime;    // 创建时间
        public long modifyTime;    // 修改时间
        public String type;        // 类型: image/video
        public int width;          // 宽度
        public int height;         // 高度
    }
    
    // 上传相关
    class UploadPathResponse extends BaseResponse {
        public UploadPathData data;
    }
    
    class UploadPathData {
        public String path;        // 临时上传路径
        public long expireTime;    // 过期时间
    }
    
    class SupportTypeResponse extends BaseResponse {
        public SupportTypeData data;
    }
    
    class SupportTypeData {
        public List<String> imageTypes;  // 支持的图片格式: ["jpg", "png", ...]
        public List<String> videoTypes;  // 支持的视频格式: ["mp4", "mov", ...]
        public long maxFileSize;         // 最大文件大小限制
    }
    
    // 存储管理
    class StorageResponse extends BaseResponse {
        public StorageData data;
    }
    
    class StorageData {
        public long totalSpace;     // 总空间 (字节)
        public long usedSpace;      // 已用空间
        public long freeSpace;      // 剩余空间
        public List<FolderInfo> folders;
    }
    
    class FolderInfo {
        public String id;
        public String name;
        public String path;
        public long size;
        public int fileCount;
    }
    
    class FolderViewResponse extends BaseResponse {
        public FolderViewData data;
    }
    
    class FolderViewData {
        public List<ManagedFolder> folders;
    }
    
    class ManagedFolder {
        public String id;
        public String name;
        public String path;
        public boolean isSystem;   // 是否系统文件夹
    }
    
    // 文件夹列表响应 (GET /p/api/v1/photo/folder/list)
    class FolderListResponse {
        public int code;
        public String msg;
        public FolderListData data;
    }
    
    class FolderListData {
        public List<FolderItem> list;
    }
    
    class FolderItem {
        public int folderId;           // 文件夹ID
        public String folderPath;      // 文件夹路径
        public int photoCount;         // 照片数量
        public int videoCount;         // 视频数量
        public int status;             // 状态
        public boolean isDefault;      // 是否默认文件夹
        public HasWriteAccess hasWriteAccess;  // 写入权限信息
        
        // 获取文件夹名称（从路径中提取）
        public String getFolderName() {
            if (folderPath == null || folderPath.isEmpty()) {
                return "未知文件夹";
            }
            int lastSlash = folderPath.lastIndexOf('/');
            if (lastSlash >= 0 && lastSlash < folderPath.length() - 1) {
                return folderPath.substring(lastSlash + 1);
            }
            return folderPath;
        }
        
        // 获取总文件数
        public int getTotalCount() {
            return photoCount + videoCount;
        }
    }
    
    class HasWriteAccess {
        public long quotaCurr;         // 当前配额使用量
        public long quotaMax;          // 配额上限
        public boolean hasWriteAccess; // 是否有写入权限
    }
    
    // 子文件夹列表响应 (GET /p/api/v1/folder_view/getFolderList)
    class SubFolderListResponse {
        public int code;
        public String msg;
        public SubFolderListData data;
    }

    class SubFolderListData {
        public List<SubFolderItem> list;
        public int total;
    }

    class SubFolderItem {
        public String name;    // 文件夹名称
        public String path;    // 文件夹路径
    }

    // 文件夹文件列表响应 (GET /p/api/v1/folder_view/getFileList)
    class FolderFileListResponse {
        public int code;
        public String msg;
        public FolderFileListData data;
    }

    class FolderFileListData {
        public List<FolderMediaItem> list;
        public int total;
    }

    class FolderMediaItem {
        public int id;                 // 媒体ID
        public int ownerId;            // 所有者ID
        public String dateTime;        // 日期时间
        public String photoDateTime;   // 照片拍摄时间
        public String fileType;        // 文件类型: jpeg/mp4等
        public String category;        // 类型: photo/video
        public String fileName;        // 文件名
        public long fileSize;          // 文件大小
        public int isCollect;          // 是否收藏
        public String mp;              // 像素
        public String filePath;        // 文件路径
        public int height;             // 高度
        public int width;              // 宽度
        public int flash;              // 闪光灯
        public String geo;             // 地理位置
        public int isLive;             // 是否实况照片
        public int mediaDuration;      // 视频时长
        public int rotation;           // 旋转角度
        public int isCanPreview;       // 是否可预览
        public String photoUUID;       // 照片UUID
        public String fileHash;        // 文件哈希
        // 缩略图信息将在另一个接口获取，或使用默认缩略图路径
    }

    // 缩略图信息（用于其他接口）
    class BrowseThumbnail {
        public String xsUrl;   // 超小尺寸
        public String sUrl;    // 小尺寸
        public String mUrl;    // 中等尺寸
        public String lUrl;    // 大尺寸
        public String originalUrl;  // 原图
        public String videoUrl;     // 视频URL
    }
    
    // 用户信息
    class UsersResponse extends BaseResponse {
        public UsersData data;
    }
    
    class UsersData {
        public List<UserInfo> users;
    }
    
    class UserInfoResponse extends BaseResponse {
        public UserInfo data;
    }
    
    class UserInfo {
        public String uid;          // 用户ID
        public String username;   // 用户名
        public String nickname;   // 昵称
        public String avatar;     // 头像URL
        public boolean isAdmin;   // 是否管理员
        public long createTime;   // 创建时间
    }
    
    // 系统信息
    class SysInfoResponse extends BaseResponse {
        public SysInfoData data;
    }
    
    class SysInfoData {
        public String version;      // 系统版本
        public String model;        // 设备型号
        public String serial;       // 序列号
        public String hostname;     // 主机名
        public long uptime;         // 运行时间
    }
    
    // 统计信息
    class PhotoStatsResponse {
        public int code;
        public String msg;
        public PhotoStatsData data;
    }
    
    class PhotoStatsData {
        public int id;
        public int photoCount;      // 总照片数
        public int videoCount;      // 总视频数
        public boolean isAdmin;
        public int nasUid;
    }
    
    // 应用版本
    class AppVersionResponse extends BaseResponse {
        public AppVersionData data;
    }
    
    class AppVersionData {
        public String version;      // 版本号
    }
    
    // 时间线
    class TimelineResponse {
        public int code;
        public String msg;
        public TimelineData data;
    }
    
    class TimelineData {
        public List<TimelineItem> list;
    }
    
    class TimelineItem {
        public int year;
        public int month;
        public int day;
        public int itemCount;
        public List<String> previewThumbs; // 预览缩略图URL列表（前4个）
    }
    
    // 时间范围请求
    class TimeRangeRequest {
        public long startTime;      // 开始时间戳
        public long endTime;        // 结束时间戳
        public int page;            // 页码
        public int pageSize;        // 每页数量
    }

    // ==================== 照片列表接口 (/p/api/v1/gallery/getList) ====================

    class GalleryListResponse {
        public int code;
        public String msg;
        public GalleryListData data;
    }

    class GalleryListData {
        public Integer count;
        public Boolean hasNext;
        public List<GalleryPhoto> list;
    }

    class GalleryPhoto {
        public int id;
        public int ownerId;
        public String dateTime;
        public String photoDateTime;
        public String fileType;
        public String category;  // "photo" or "video"
        public String fileName;
        public long fileSize;
        public String description;
        public int isCollect;
        public String model;
        public String fumber;
        public String exposureTime;
        public String isoSpeedRatings;
        public String focalLength;
        public String mp;
        public String filePath;
        public String showFilePath;
        public int height;
        public int width;
        public String make;
        public String exposureProgram;
        public String meteringMode;
        public String geo;
        public int isLive;
        public int rotation;
        public int isCanPreview;
        public GalleryPhotoAdditional additional;
        public String photoUUID;
    }

    class GalleryPhotoAdditional {
        public GalleryThumbnail thumbnail;
        public List<Object> tags;
    }

    class GalleryThumbnail {
        public String mUrl;   // 中等尺寸
        public String sUrl;   // 小尺寸
        public String xsUrl;  // 超小尺寸
        public String xxsUrl; // 超超小尺寸
        public String videoUrl;
        public String originalUrl; // 原图
    }

    // ==================== 照片详情接口 ====================

    class PhotoDetailResponse {
        public int code;
        public String msg;
        public PhotoDetailData data;
    }

    class PhotoDetailData {
        public PhotoDetailInfo info;
    }

    class PhotoDetailInfo {
        public int id;
        public int ownerId;
        public String dateTime;
        public String photoDateTime;
        public String fileType;
        public String category;
        public String fileName;
        public long fileSize;
        public String description;
        public int isCollect;
        public String model;
        public String make;
        public String fNumber;
        public String exposureTime;
        public String isoSpeedRatings;
        public String focalLength;
        public String mp;
        public String filePath;
        public int height;
        public int width;
        public String exposureProgram;
        public String meteringMode;
        public String geo;
        public int isLive;
        public int rotation;
        public int isCanPreview;
        public String photoUUID;
        public GalleryPhotoAdditional additional;
    }

    // ==================== 地点相关 ====================

    class GeoListResponse {
        public int code;
        public String msg;
        public GeoListData data;
    }

    class GeoListData {
        public Integer count;
        public Boolean hasNext;
        public List<GeoItem> list;
    }

    class GeoItem {
        public String country;
        public String city;
        public int itemCount;
        public String posterUrl;
    }

    // ==================== 搜索/筛选请求模型 ====================

    class GeoSearchRequest {
        public String keyword = "";
        public List<GeoFilter> filters;
        public List<String> antiFilters = new java.util.ArrayList<>();

        public GeoSearchRequest(String country, String city) {
            GeoFilter filter = new GeoFilter();
            filter.filterName = "photo_location";
            filter.filterValue = country;

            GeoSubFilter subFilter = new GeoSubFilter();
            subFilter.filterName = country;
            subFilter.filterValue = city;
            filter.subFilters = new java.util.ArrayList<>();
            filter.subFilters.add(subFilter);

            this.filters = new java.util.ArrayList<>();
            this.filters.add(filter);
        }
    }

    class GeoFilter {
        public String filterName;
        public String filterValue;
        public List<GeoSubFilter> subFilters;
    }

    class GeoSubFilter {
        public String filterName;
        public String filterValue;
    }

    class SearchResultsResponse {
        public int code;
        public String msg;
        public SearchResultsData data;
    }

    class SearchResultsData {
        public List<GalleryPhoto> list;
        public Integer count;
        public Boolean hasNext;
        public Integer total;
    }

    // ==================== 人物识别模型 ====================

    class PersonListResponse {
        public int code;
        public String msg;
        public PersonListData data;
    }

    class PersonListData {
        public List<PersonItem> list;
    }

    class PersonItem {
        public int id;
        public String name;
        public int faceId;
        public int itemCount;
        public String birthday;
        public boolean isHide;
    }

    class PersonTimelineResponse {
        public int code;
        public String msg;
        public PersonTimelineData data;
    }

    class PersonTimelineData {
        public List<PersonTimelineItem> list;
    }

    class PersonTimelineItem {
        public int year;
        public int month;
        public int day;
        public int itemCount;
    }

}
