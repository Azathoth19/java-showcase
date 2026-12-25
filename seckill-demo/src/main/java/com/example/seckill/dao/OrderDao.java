package com.example.seckill.dao;

import com.example.seckill.model.SeckillOrder;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 订单数据访问层。
 * 落库时依赖 seckill_order 表的唯一索引 uk_user_goods，
 * 从数据库层兜底「同一用户同一商品只下一单」。
 */
@Mapper
public interface OrderDao {

    @Insert("INSERT INTO seckill_order(user_id, goods_id, goods_name, price, status) " +
            "VALUES(#{userId}, #{goodsId}, #{goodsName}, #{price}, #{status})")
    int insertOrder(SeckillOrder order);

    /**
     * 判断用户是否已经秒杀过该商品。
     * 走 uk_user_goods 唯一索引，查询是 O(log n)，很快。
     */
    @org.apache.ibatis.annotations.Select(
            "SELECT COUNT(1) FROM seckill_order WHERE user_id = #{userId} AND goods_id = #{goodsId}")
    int countByUserAndGoods(@Param("userId") long userId, @Param("goodsId") long goodsId);
}
