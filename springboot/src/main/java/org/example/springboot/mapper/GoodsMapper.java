package org.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.Goods;

/**
 * 物品Mapper接口
 */
@Mapper
public interface GoodsMapper extends BaseMapper<Goods> {
}
