package cn.breeze.modules.promotion.mapper;

import cn.breeze.modules.promotion.entity.dos.BargainActivityGoods;
import cn.breeze.modules.promotion.entity.vos.bargain.BargainActivityGoodsListVO;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 *
 * 砍价活动商品数据处理层
 *
 * @author qiuqiu
 * @date 2021/7/1
 */
public interface BargainActivityGoodsMapper extends BaseMapper<BargainActivityGoods> {

    /**
     * 获取砍价商品VO分页
     * @param page 分页
     * @param queryWrapper 查询条件
     * @return 砍价商品VO分页
     */
    @Select("SELECT * FROM breeze_bargain_activity_goods ${ew.customSqlSegment}")
    IPage<BargainActivityGoodsListVO> bargainActivityGoodsVOPage(
            IPage<BargainActivityGoods> page, @Param(Constants.WRAPPER) Wrapper<BargainActivityGoods> queryWrapper);
}
