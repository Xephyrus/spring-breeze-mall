package cn.breeze.common.vo;

import static org.assertj.core.api.Assertions.assertThat;

import cn.breeze.modules.file.entity.dto.FileOwnerDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 对齐 Alipay {@code StringUtils.isEmpty}：纯空白日期参数仍视为未传。
 */
class SearchDateWhitespaceTest {

    @Test
    @DisplayName("SearchVO 的纯空白日期不参与日期筛选")
    void searchVoIgnoresWhitespaceDates() {
        SearchVO vo = new SearchVO();
        vo.setStartDate(" ");
        vo.setEndDate("\t\n");

        assertThat(vo.getConvertStartDate()).isNull();
        assertThat(vo.getConvertEndDate()).isNull();
    }

    @Test
    @DisplayName("FileOwnerDTO 的纯空白日期不参与日期筛选")
    void fileOwnerDtoIgnoresWhitespaceDates() {
        FileOwnerDTO dto = new FileOwnerDTO();
        dto.setStartDate(" ");
        dto.setEndDate("\t\n");

        assertThat(dto.getConvertStartDate()).isNull();
        assertThat(dto.getConvertEndDate()).isNull();
    }
}
