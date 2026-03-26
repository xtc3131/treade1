package org.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.OrderReview;

/**
 * 订单评价Mapper接口
 */
@Mapper
public interface OrderReviewMapper extends BaseMapper<OrderReview> {
}
