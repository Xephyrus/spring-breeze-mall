package cn.breeze.modules.wxchannels.entity.dto;

import cn.breeze.common.utils.Strings;
import cn.breeze.modules.wxchannels.entity.dos.WxChannelGoods;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class WxChannelGoodsSearchParams extends cn.breeze.common.vo.PageVO {

    @Schema(description = "商品名称")
    private String goodsName;

    @Schema(description = "状态 APPROVED,PENDING,REJECTED")
    private String status;

    public QueryWrapper<WxChannelGoods> queryWrapper() {
        QueryWrapper<WxChannelGoods> wrapper = new QueryWrapper<>();
        wrapper.like(Strings.isNotEmpty(goodsName), "goods_name", goodsName);
        wrapper.eq(Strings.isNotEmpty(status), "status", status);
        wrapper.eq("delete_flag", false);
        return wrapper;
    }
}
