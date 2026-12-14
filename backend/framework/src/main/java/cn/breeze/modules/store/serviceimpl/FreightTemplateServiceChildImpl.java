package cn.breeze.modules.store.serviceimpl;

import cn.breeze.modules.store.entity.dos.FreightTemplateChild;
import cn.breeze.modules.store.repository.FreightTemplateChildRepository;
import cn.breeze.modules.store.service.FreightTemplateChildService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 配送子模板业务层实现
 *
 * @author Bulbasaur
 * @since 2020-03-07 09:24:33
 */
@Service
@RequiredArgsConstructor
public class FreightTemplateServiceChildImpl implements FreightTemplateChildService {

    private final FreightTemplateChildRepository freightTemplateChildRepository;

    @Override
    public List<FreightTemplateChild> getFreightTemplateChild(String freightTemplateId) {
        return freightTemplateChildRepository.listByTemplateId(freightTemplateId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addFreightTemplateChild(List<FreightTemplateChild> freightTemplateChildren) {
        return freightTemplateChildRepository.saveBatch(freightTemplateChildren);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeFreightTemplate(String freightTemplateId) {
        return freightTemplateChildRepository.deleteByTemplateId(freightTemplateId) > 0;
    }
}
