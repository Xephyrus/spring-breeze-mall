package cn.breeze.modules.system.service;

import cn.breeze.modules.order.order.entity.vo.OrderDetailVO;
import cn.breeze.modules.system.entity.dos.Logistics;
import cn.breeze.modules.system.entity.dto.LogisticsSetting;
import cn.breeze.modules.system.entity.vo.Traces;
import java.util.List;
import java.util.Map;

/**
 * 物流公司业务层
 *
 * @author Chopper
 * @since 2020/11/17 8:02 下午
 */
public interface LogisticsService {

    /**
     * 新增物流公司。
     *
     * @param logistics 物流公司
     * @return 是否成功
     */
    boolean save(Logistics logistics);

    /**
     * 按主键查询。
     *
     * @param id 主键
     * @return 物流公司，不存在时返回 null
     */
    Logistics getById(String id);

    /**
     * 按主键更新。
     *
     * @param logistics 物流公司
     * @return 是否成功
     */
    boolean updateById(Logistics logistics);

    /**
     * 按主键删除。
     *
     * @param id 主键
     * @return 是否成功
     */
    boolean removeById(String id);

    /**
     * 物流公司分页。
     *
     * @param page 分页参数
     * @return 分页结果
     */
    com.baomidou.mybatisplus.core.metadata.IPage<Logistics> page(
            com.baomidou.mybatisplus.core.metadata.IPage<Logistics> page);

    /**
     * 查询物流信息
     *
     * @param logisticsId 物流公司ID
     * @param logisticsNo 单号
     * @param phone       手机号
     * @return
     */
    Traces getLogisticTrack(String logisticsId, String logisticsNo, String phone);

    /**
     * 获取物流信息
     * @param logisticsId
     * @param logisticsNo
     * @param phone
     * @param from
     * @param to
     * @return
     */
    Traces getLogisticMapTrack(String logisticsId, String logisticsNo, String phone, String from, String to);

    /**
     * 打印电子面单
     * @param orderSn 订单编号
     * @param logisticsId 物流Id
     * @return
     */
    Map<String, Object> labelOrder(String orderSn, String logisticsId);

    /**
     * 顺丰平台下单
     * @param orderDetailVO 订单信息
     * @return 顺丰单号
     */
    String sfCreateOrder(OrderDetailVO orderDetailVO);

    /**
     * 获取已开启的物流公司列表
     *
     * @return 物流公司列表
     */
    List<Logistics> getOpenLogistics();

    /**
     * 获取物流设置
     * @return
     */
    LogisticsSetting getLogisticsSetting();
}
