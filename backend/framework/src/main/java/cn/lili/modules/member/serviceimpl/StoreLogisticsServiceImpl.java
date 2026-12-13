package cn.lili.modules.member.serviceimpl;

import cn.lili.common.security.context.UserContext;
import cn.lili.modules.member.service.StoreLogisticsService;
import cn.lili.modules.store.entity.dos.StoreLogistics;
import cn.lili.modules.store.entity.dto.StoreLogisticsCustomerDTO;
import cn.lili.modules.system.entity.vo.StoreLogisticsVO;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;

/**
 * 物流公司业务层实现
 *
 * @author Chopper
 * @since 2020/11/17 8:02 下午
 */
@Service
@lombok.RequiredArgsConstructor
public class StoreLogisticsServiceImpl implements StoreLogisticsService {

    private final cn.lili.modules.member.repository.StoreLogisticsRepository storeLogisticsRepository;

    @Override
    public List<StoreLogisticsVO> getStoreLogistics(String storeId) {
        return storeLogisticsRepository.listAll(storeId);
    }

    @Override
    public List<StoreLogisticsVO> getStoreSelectedLogistics(String storeId) {
        return storeLogisticsRepository.listSelected(storeId);
    }

    @Override
    public List<String> getStoreSelectedLogisticsName(String storeId) {
        return storeLogisticsRepository.listSelectedNames(storeId);
    }

    @Override
    public List<StoreLogisticsVO> getStoreSelectedLogisticsUseFaceSheet(String storeId) {
        return storeLogisticsRepository.listSelectedSupportingFaceSheet(storeId);
    }

    @Override
    public StoreLogistics update(
            String logisticsId, String storeId, StoreLogisticsCustomerDTO storeLogisticsCustomerDTO) {
        storeLogisticsRepository.deleteByStoreAndLogistics(storeId, logisticsId);
        StoreLogistics ResultstoreLogistics = new StoreLogistics(storeLogisticsCustomerDTO);
        ResultstoreLogistics.setStoreId(storeId);
        ResultstoreLogistics.setLogisticsId(logisticsId);
        storeLogisticsRepository.insert(ResultstoreLogistics);
        return ResultstoreLogistics;
    }

    @Override
    public StoreLogistics getStoreLogisticsInfo(String logisticsId) {
        String storeId = Objects.requireNonNull(UserContext.getCurrentUser()).getStoreId();
        return storeLogisticsRepository
                .findByStoreAndLogistics(storeId, logisticsId)
                .orElse(null);
    }

    @Override
    public List<StoreLogisticsVO> getOpenStoreLogistics(String storeId) {
        List<StoreLogisticsVO> openStoreLogistics = storeLogisticsRepository.listOpen(storeId);
        for (StoreLogisticsVO storeLogisticsVO : openStoreLogistics) {
            storeLogisticsVO.setSelected("1");
        }
        return openStoreLogistics;
    }

    @Override
    public List<StoreLogisticsVO> getCloseStoreLogistics(String storeId) {
        return storeLogisticsRepository.listClosed(storeId);
    }

    @Override
    public StoreLogistics add(String logisticsId, String storeId, StoreLogisticsCustomerDTO storeLogisticsCustomerDTO) {
        // 判断是否已经选择过，如果没有选择则进行添加
        StoreLogistics storeLogistics = null;
        if (storeLogisticsRepository
                .findByStoreAndLogistics(storeId, logisticsId)
                .isEmpty()) {
            storeLogistics = new StoreLogistics(storeLogisticsCustomerDTO);
            storeLogistics.setStoreId(storeId);
            storeLogistics.setLogisticsId(logisticsId);
            storeLogisticsRepository.insert(storeLogistics);
            return storeLogistics;
        }
        return null;
    }

    @Override
    public boolean removeStoreLogistics(String logisticsId, String storeId) {
        return storeLogisticsRepository.deleteByStoreAndLogistics(storeId, logisticsId) > 0;
    }
}
