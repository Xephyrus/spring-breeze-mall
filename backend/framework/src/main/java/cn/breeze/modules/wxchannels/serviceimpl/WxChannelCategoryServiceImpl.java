package cn.breeze.modules.wxchannels.serviceimpl;

import cn.breeze.cache.Cache;
import cn.breeze.cache.CachePrefix;
import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.utils.CollUtils;
import cn.breeze.common.vo.PageVO;
import cn.breeze.modules.wxchannels.entity.dos.WxChannelCategory;
import cn.breeze.modules.wxchannels.entity.dto.WxChannelCategorySubmitDTO;
import cn.breeze.modules.wxchannels.entity.dto.WxChannelCategorySubmitItemDTO;
import cn.breeze.modules.wxchannels.entity.dto.WxChannelsCategoryDTO;
import cn.breeze.modules.wxchannels.entity.enums.WxChannelCategoryStatus;
import cn.breeze.modules.wxchannels.repository.WxChannelRepository;
import cn.breeze.modules.wxchannels.service.WxChannelCategoryService;
import cn.breeze.modules.wxchannels.service.WxChannelsApiService;
import cn.breeze.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WxChannelCategoryServiceImpl implements WxChannelCategoryService {

    private final Cache<Object> cache;
    private final WxChannelsApiService wxChannelsApiService;

    private final WxChannelRepository wxChannelRepository;

    @Override
    public IPage<WxChannelCategory> page(PageVO page, String status) {
        return wxChannelRepository.pageCategories(PageUtil.initPage(page), status);
    }

    @Override
    public void submit(WxChannelCategorySubmitDTO dto) {
        if (dto == null || CollUtils.isEmpty(dto.getItems())) {
            throw new ServiceException(ResultCode.PARAMS_ERROR);
        }
        if (dto.getItems().size() > 10) {
            throw new ServiceException(ResultCode.ERROR);
        }
        List<WxChannelCategory> list =
                dto.getItems().stream().map(this::toEntity).collect(Collectors.toList());
        wxChannelRepository.saveCategories(list);
    }

    @Override
    public List<WxChannelsCategoryDTO> listAllThirdCategory(boolean forceRefresh) {
        String key = CachePrefix.WX_CHANNELS_THIRD_CATEGORY.getPrefix() + "all";
        if (!forceRefresh) {
            List<WxChannelsCategoryDTO> cached = cache.get(key);
            if (cached != null) {
                return cached;
            }
        }
        List<WxChannelsCategoryDTO> list = wxChannelsApiService.getThirdCategories();
        if (list != null && !list.isEmpty()) {
            cache.put(key, list, 1L, TimeUnit.DAYS);
        }
        return list;
    }

    @Override
    public boolean updateById(WxChannelCategory category) {
        return wxChannelRepository.updateCategoryById(category);
    }

    @Override
    public boolean removeById(String id) {
        return wxChannelRepository.deleteCategoryById(id);
    }

    private WxChannelCategory toEntity(WxChannelCategorySubmitItemDTO item) {
        WxChannelCategory e = new WxChannelCategory();
        e.setWxCategoryId(item.getWxCategoryId());
        e.setWxCategoryName(item.getWxCategoryName());
        e.setPlatformCategoryId(item.getPlatformCategoryId());
        e.setPlatformCategoryName(item.getPlatformCategoryName());
        e.setMaterials(item.getMaterials());
        e.setStatus(WxChannelCategoryStatus.PENDING.name());
        e.setCreateTime(new Date());
        e.setUpdateTime(new Date());
        e.setDeleteFlag(false);
        return e;
    }
}
