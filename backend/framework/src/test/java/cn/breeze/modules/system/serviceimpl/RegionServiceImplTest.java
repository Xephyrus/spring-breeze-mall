package cn.breeze.modules.system.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.breeze.cache.Cache;
import cn.breeze.modules.system.entity.dos.Region;
import cn.breeze.modules.system.repository.SystemSettingRepository;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * 对齐原 ArrayUtils.remove 两次的边界：两段路径返回空前缀，不足两段抛越界异常。
 */
class RegionServiceImplTest {

    @Test
    void twoSegmentPathProducesRegionItself() {
        SystemSettingRepository repository = mock(SystemSettingRepository.class);
        Region region = region("0,1");
        when(repository.findRegionByCityCodeAndName("city", "town")).thenReturn(Optional.of(region));
        RegionServiceImpl service = new RegionServiceImpl(mock(Cache.class), repository);

        Map<String, Object> result = service.getRegion("city", "town");

        assertThat(result).containsEntry("id", "leaf").containsEntry("name", "Leaf");
    }

    @Test
    void pathWithFewerThanTwoSegmentsThrows() {
        SystemSettingRepository repository = mock(SystemSettingRepository.class);
        when(repository.findRegionByCityCodeAndName("city", "town")).thenReturn(Optional.of(region("0")));
        RegionServiceImpl service = new RegionServiceImpl(mock(Cache.class), repository);

        assertThatThrownBy(() -> service.getRegion("city", "town"))
                .isInstanceOf(IndexOutOfBoundsException.class);
    }

    private static Region region(String path) {
        Region region = new Region();
        region.setId("leaf");
        region.setName("Leaf");
        region.setPath(path);
        return region;
    }
}
