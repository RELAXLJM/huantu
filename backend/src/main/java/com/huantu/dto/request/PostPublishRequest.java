package com.huantu.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 发帖请求
 */
public class PostPublishRequest {

    @NotBlank(message = "内容不能为空")
    @Size(max = 2000, message = "内容最长2000字")
    private String content;

    private String title;

    private String images;          // 图片URL列表，逗号分隔

    private String city;

    private String cityCode;

    private String locationTag;     // 位置标签

    private Integer isLocalAuth;    // 是否本地人认证

    private Long scenicId;          // 关联景点ID

    private Long id;                // 草稿ID（编辑已有草稿时传，新建不传）

    private Integer draft;          // 1=存草稿，0/空=直接发布

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getImages() { return images; }
    public void setImages(String images) { this.images = images; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getCityCode() { return cityCode; }
    public void setCityCode(String cityCode) { this.cityCode = cityCode; }

    public String getLocationTag() { return locationTag; }
    public void setLocationTag(String locationTag) { this.locationTag = locationTag; }

    public Integer getIsLocalAuth() { return isLocalAuth; }
    public void setIsLocalAuth(Integer isLocalAuth) { this.isLocalAuth = isLocalAuth; }

    public Long getScenicId() { return scenicId; }
    public void setScenicId(Long scenicId) { this.scenicId = scenicId; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getDraft() { return draft; }
    public void setDraft(Integer draft) { this.draft = draft; }
}
