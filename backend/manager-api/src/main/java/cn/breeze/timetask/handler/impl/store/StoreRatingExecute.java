package cn.breeze.timetask.handler.impl.store;

import cn.breeze.common.enums.SwitchEnum;
import cn.breeze.modules.member.entity.vo.StoreRatingVO;
import cn.breeze.modules.member.service.MemberEvaluationService;
import cn.breeze.modules.store.entity.dos.Store;
import cn.breeze.modules.store.entity.enums.StoreStatusEnum;
import cn.breeze.modules.store.service.StoreService;
import cn.breeze.timetask.handler.EveryDayExecute;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 店铺评分
 *
 * @author Chopper
 * @since 2021/3/15 5:30 下午
 */
@Component
@RequiredArgsConstructor
public class StoreRatingExecute implements EveryDayExecute {
    /**
     * 店铺
     */
    private final StoreService storeService;
    /**
     * 客户评价
     */
    private final MemberEvaluationService memberEvaluationService;

    @Override
    public void execute() {
        // 获取所有开启的店铺
        List<Store> storeList = storeService.listByStatus(StoreStatusEnum.OPEN.name());
        for (Store store : storeList) {
            // 店铺所有开启的评价
            StoreRatingVO storeRatingVO =
                    memberEvaluationService.getStoreRatingVO(store.getId(), SwitchEnum.OPEN.name());

            if (storeRatingVO != null) {
                // 保存评分（条件与赋值收进 StoreRepository.updateRatings）
                storeService.updateRatings(
                        store.getId(),
                        storeRatingVO.getDescriptionScore(),
                        storeRatingVO.getDeliveryScore(),
                        storeRatingVO.getServiceScore());
            }
        }
    }
}
