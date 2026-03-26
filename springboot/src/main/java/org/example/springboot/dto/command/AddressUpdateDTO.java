package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 更新收货地址命令DTO
 */
@Data
@Schema(description = "更新收货地址命令")
public class AddressUpdateDTO {

    @NotNull(message = "地址ID不能为空")
    @Schema(description = "地址ID")
    private Long id;

    @NotBlank(message = "联系人不能为空")
    @Schema(description = "联系人")
    private String contactName;

    @NotBlank(message = "联系电话不能为空")
    @Schema(description = "联系电话")
    private String contactPhone;

    @NotBlank(message = "详细地址不能为空")
    @Schema(description = "详细地址")
    private String address;

    @Schema(description = "是否默认：0否 1是")
    private Integer isDefault;
}
