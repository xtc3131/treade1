package org.example.springboot.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.command.NoticeCreateDTO;
import org.example.springboot.dto.command.NoticeUpdateDTO;
import org.example.springboot.dto.response.NoticeResponseDTO;
import org.example.springboot.entity.Notice;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.NoticeMapper;
import org.example.springboot.service.convert.NoticeConvert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 公告服务类
 */
@Slf4j
@Service
public class NoticeService {

    @Resource
    private NoticeMapper noticeMapper;

    /**
     * 获取已发布公告列表（前台）
     */
    public List<NoticeResponseDTO> getPublishedList() {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notice::getStatus, 1)
               .orderByDesc(Notice::getCreateTime);
        List<Notice> list = noticeMapper.selectList(wrapper);
        return list.stream()
                   .map(NoticeConvert::toResponseDTO)
                   .collect(Collectors.toList());
    }

    /**
     * 获取公告详情
     */
    public NoticeResponseDTO getDetail(Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }
        // 前台访问时检查状态
        if (notice.getStatus() != 1) {
            throw new BusinessException("公告不存在或已下架");
        }
        return NoticeConvert.toResponseDTO(notice);
    }

    /**
     * 获取公告详情（管理端，不检查状态）
     */
    public NoticeResponseDTO getDetailForAdmin(Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }
        return NoticeConvert.toResponseDTO(notice);
    }

    /**
     * 分页查询公告（管理端）
     */
    public Page<NoticeResponseDTO> getPage(Long current, Long size, String title, Integer status) {
        Page<Notice> page = new Page<>(current, size);
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(title)) {
            wrapper.like(Notice::getTitle, title);
        }
        if (status != null) {
            wrapper.eq(Notice::getStatus, status);
        }
        wrapper.orderByDesc(Notice::getCreateTime);
        
        Page<Notice> noticePage = noticeMapper.selectPage(page, wrapper);
        
        Page<NoticeResponseDTO> resultPage = new Page<>(current, size, noticePage.getTotal());
        resultPage.setRecords(noticePage.getRecords().stream()
                .map(NoticeConvert::toResponseDTO)
                .collect(Collectors.toList()));
        return resultPage;
    }

    /**
     * 新增公告
     */
    @Transactional(rollbackFor = Exception.class)
    public void create(NoticeCreateDTO dto) {
        Notice notice = NoticeConvert.toEntity(dto);
        noticeMapper.insert(notice);
        log.info("新增公告成功，ID: {}", notice.getId());
    }

    /**
     * 更新公告
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(NoticeUpdateDTO dto) {
        Notice notice = noticeMapper.selectById(dto.getId());
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }
        
        if (StrUtil.isNotBlank(dto.getTitle())) {
            notice.setTitle(dto.getTitle());
        }
        if (StrUtil.isNotBlank(dto.getContent())) {
            notice.setContent(dto.getContent());
        }
        
        noticeMapper.updateById(notice);
        log.info("更新公告成功，ID: {}", dto.getId());
    }

    /**
     * 切换公告状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }
        
        // 切换状态：0->1, 1->0
        notice.setStatus(notice.getStatus() == 1 ? 0 : 1);
        noticeMapper.updateById(notice);
        log.info("切换公告状态成功，ID: {}, 新状态: {}", id, notice.getStatus());
    }

    /**
     * 删除公告
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }
        noticeMapper.deleteById(id);
        log.info("删除公告成功，ID: {}", id);
    }
}
