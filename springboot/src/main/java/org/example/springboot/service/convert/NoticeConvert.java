package org.example.springboot.service.convert;

import org.example.springboot.dto.command.NoticeCreateDTO;
import org.example.springboot.dto.response.NoticeResponseDTO;
import org.example.springboot.entity.Notice;

/**
 * 公告对象转换器
 */
public class NoticeConvert {

    /**
     * CreateDTO 转 Entity
     */
    public static Notice toEntity(NoticeCreateDTO dto) {
        if (dto == null) {
            return null;
        }
        Notice notice = new Notice();
        notice.setTitle(dto.getTitle());
        notice.setContent(dto.getContent());
        notice.setStatus(1); // 默认发布状态
        return notice;
    }

    /**
     * Entity 转 ResponseDTO
     */
    public static NoticeResponseDTO toResponseDTO(Notice entity) {
        if (entity == null) {
            return null;
        }
        NoticeResponseDTO dto = new NoticeResponseDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setContent(entity.getContent());
        dto.setStatus(entity.getStatus());
        dto.setCreateTime(entity.getCreateTime());
        dto.setUpdateTime(entity.getUpdateTime());
        return dto;
    }
}
