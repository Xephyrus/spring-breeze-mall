package cn.breeze.modules.system.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.breeze.cache.Cache;
import cn.breeze.modules.system.entity.dos.Region;
import cn.breeze.modules.system.repository.SystemSettingRepository;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** 两段及以下路径都按无上级处理，不因历史异常数据导致地区接口返回 500。 */
@ExtendWith(MockitoExtension.class)
class RegionServiceImplTest {

    @Mock
    private Cache<Object> cache;

    @Test
    void twoSegmentPathProducesRegionItself() {
        SystemSettingRepository repository = mock(SystemSettingRepository.class);
        Region region = region("0,1");
        when(repository.findRegionByCityCodeAndName("city", "town")).thenReturn(Optional.of(region));
        RegionServiceImpl service = new RegionServiceImpl(cache, repository);

        Map<String, Object> result = service.getRegion("city", "town");

        assertThat(result).containsEntry("id", "leaf").containsEntry("name", "Leaf");
    }

    @Test
    void pathWithFewerThanTwoSegmentsUsesNoAncestors() {
        SystemSettingRepository repository = mock(SystemSettingRepository.class);
        when(repository.findRegionByCityCodeAndName("city", "town")).thenReturn(Optional.of(region("0")));
        RegionServiceImpl service = new RegionServiceImpl(cache, repository);

        assertThat(service.getRegion("city", "town"))
                .containsEntry("id", "leaf")
                .containsEntry("name", "Leaf");
    }

    private static Region region(String path) {
        Region region = new Region();
        region.setId("leaf");
        region.setName("Leaf");
        region.setPath(path);
        return region;
    }
}
