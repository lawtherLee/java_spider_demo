package com.jdspider.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 京东商品，对应数据库 jdspider.jd_item 表。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Item implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 id */
    private Long id;

    /** 商品集合 id */
    private Long spu;

    /** 商品最小品类单元 id */
    private Long sku;

    /** 商品标题 */
    private String title;

    /** 商品价格 */
    private Double price;

    /** 商品图片 */
    private String pic;

    /** 商品详情地址 */
    private String url;

    /** 创建时间 */
    private String created;

    /** 更新时间 */
    private String updated;
}
