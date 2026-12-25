package com.example.seckill.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 秒杀订单实体。
 * 对应数据库表 seckill_order。
 *
 * status 状态机：
 *   0 = 排队中（已进消息队列，还没落库）
 *   1 = 已下单（消费者落库成功）
 *   2 = 已支付
 *   3 = 已取消
 */
public class SeckillOrder {

    public static final int STATUS_QUEUING = 0;
    public static final int STATUS_CREATED = 1;
    public static final int STATUS_PAID = 2;
    public static final int STATUS_CANCELLED = 3;

    private Long id;
    private Long userId;
    private Long goodsId;
    private String goodsName;
    private BigDecimal price;
    private Integer status;
    private LocalDateTime createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getGoodsId() { return goodsId; }
    public void setGoodsId(Long goodsId) { this.goodsId = goodsId; }

    public String getGoodsName() { return goodsName; }
    public void setGoodsName(String goodsName) { this.goodsName = goodsName; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
