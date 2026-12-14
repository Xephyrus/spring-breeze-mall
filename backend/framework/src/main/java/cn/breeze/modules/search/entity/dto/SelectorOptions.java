package cn.breeze.modules.search.entity.dto;

import java.util.List;
import lombok.Data;

/**
 * @author paulG
 * @since 2020/10/20
 **/
@Data
public class SelectorOptions {

    private String name;

    private String value;

    private String url;

    private List<SelectorOptions> otherOptions;
}
