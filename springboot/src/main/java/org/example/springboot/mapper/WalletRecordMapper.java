package org.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.springboot.entity.WalletRecord;

/**
 * 钱包流水Mapper接口
 */
@Mapper
public interface WalletRecordMapper extends BaseMapper<WalletRecord> {
}
