package cn.breeze.modules.wxchannels.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Data;

@Data
public class WxChannelCategorySubmitDTO {

    @Schema(description = "类目提审项")
    @NotEmpty
    @Valid
    private List<WxChannelCategorySubmitItemDTO> items;
}
