/**
 * 作者：mike
 * 日期：2026-03-30
 */
package cn.breeze.modules.goods.serviceimpl;

import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.goods.entity.dos.GoodsGroup;
import cn.breeze.modules.goods.service.GoodsGroupService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.stereotype.Service;

/**
 * 商品分组业务服务实现类。
 * <p>
 * 基于 MyBatis-Plus 的 {@link ServiceImpl} 实现通用 CRUD。
 * </p>
 *
 * @author mike
 * @date 2026-03-30
 */
@Service
@lombok.RequiredArgsConstructor
public class GoodsGroupServiceImpl implements GoodsGroupService {

    private final cn.breeze.modules.goods.repository.GoodsGroupRepository goodsGroupRepository;

    @Override
    public IPage<GoodsGroup> getByPage(PageVO pageVO) {
        return goodsGroupRepository.pageByCreateTimeDesc(PageUtil.initPage(pageVO));
    }

    @Override
    public java.util.List<GoodsGroup> list() {
        return goodsGroupRepository.listAll();
    }

    @Override
    public GoodsGroup getById(String id) {
        return goodsGroupRepository.findById(id).orElse(null);
    }

    @Override
    public boolean save(GoodsGroup goodsGroup) {
        return goodsGroupRepository.insert(goodsGroup);
    }

    @Override
    public boolean updateById(GoodsGroup goodsGroup) {
        return goodsGroupRepository.updateById(goodsGroup);
    }

    @Override
    public boolean removeById(String id) {
        return goodsGroupRepository.deleteById(id);
    }
}
