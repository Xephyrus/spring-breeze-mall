package cn.breeze.modules.member.serviceimpl;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.member.entity.dos.StoreCollection;
import cn.breeze.modules.member.entity.dto.CollectionDTO;
import cn.breeze.modules.member.entity.enums.ExperienceRuleEnum;
import cn.breeze.modules.member.entity.vo.StoreCollectionVO;
import cn.breeze.modules.member.repository.StoreCollectionRepository;
import cn.breeze.modules.member.service.MemberExperienceService;
import cn.breeze.modules.member.service.StoreCollectionService;
import cn.breeze.modules.store.service.StoreService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 客户店铺收藏业务层实现
 *
 * @author Chopper
 * @since 2020/11/18 2:52 下午
 */
@Service
@RequiredArgsConstructor
public class StoreCollectionServiceImpl implements StoreCollectionService {

    private final StoreService storeService;
    private final MemberExperienceService memberExperienceService;

    private final StoreCollectionRepository storeCollectionRepository;

    @Override
    public IPage<StoreCollectionVO> storeCollection(PageVO pageVo) {
        QueryWrapper<StoreCollectionVO> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("sc.member_id", UserContext.getCurrentUser().getId());
        queryWrapper.orderByDesc("sc.create_time");
        return storeCollectionRepository.pageCollectionVO(PageUtil.initPage(pageVo), queryWrapper);
    }

    @Override
    public boolean isCollection(String storeId) {
        return storeCollectionRepository
                .findByMemberAndStore(UserContext.getCurrentUser().getId(), storeId)
                .isPresent();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StoreCollection addStoreCollection(String storeId) {
        if (storeCollectionRepository
                .findByMemberAndStore(UserContext.getCurrentUser().getId(), storeId)
                .isEmpty()) {
            StoreCollection storeCollection =
                    new StoreCollection(UserContext.getCurrentUser().getId(), storeId);
            storeCollectionRepository.insert(storeCollection);
            storeService.updateStoreCollectionNum(new CollectionDTO(storeId, 1));
            memberExperienceService.grantExperience(
                    UserContext.getCurrentUser().getId(), ExperienceRuleEnum.FOLLOW_STORE, storeId, "关注店铺，赠送经验值");
            return storeCollection;
        }
        throw new ServiceException(ResultCode.USER_COLLECTION_EXIST);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteStoreCollection(String storeId) {
        storeService.updateStoreCollectionNum(new CollectionDTO(storeId, -1));
        return storeCollectionRepository.deleteByMemberAndStore(
                        UserContext.getCurrentUser().getId(), storeId)
                > 0;
    }
}
