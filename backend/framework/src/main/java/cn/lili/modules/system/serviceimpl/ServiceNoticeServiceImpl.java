package cn.lili.modules.system.serviceimpl;

import cn.lili.common.vo.PageVO;
import cn.lili.common.vo.SearchVO;
import cn.lili.modules.system.entity.dos.ServiceNotice;
import cn.lili.modules.system.repository.ServiceNoticeRepository;
import cn.lili.modules.system.service.ServiceNoticeService;
import cn.lili.mybatis.util.PageUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Collection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 服务订阅消息业务层实现。
 *
 * <p>不再继承 {@code ServiceImpl}：分页与增删改都由 {@link ServiceNoticeRepository} 收口。
 *
 * @author Chopper
 * @since 2020/11/17 8:02 下午
 */
@Service
@RequiredArgsConstructor
public class ServiceNoticeServiceImpl implements ServiceNoticeService {

    private final ServiceNoticeRepository serviceNoticeRepository;

    @Override
    public IPage<ServiceNotice> getByPage(ServiceNotice entity, SearchVO searchVO, PageVO pageVO) {
        return serviceNoticeRepository.page(PageUtil.initPage(pageVO), PageUtil.initWrapper(entity, searchVO));
    }

    @Override
    public ServiceNotice getById(String id) {
        return serviceNoticeRepository.findById(id).orElse(null);
    }

    @Override
    public boolean saveOrUpdate(ServiceNotice serviceNotice) {
        return serviceNoticeRepository.saveOrUpdate(serviceNotice);
    }

    @Override
    public boolean removeByIds(Collection<String> ids) {
        return serviceNoticeRepository.deleteByIds(ids) > 0;
    }
}
