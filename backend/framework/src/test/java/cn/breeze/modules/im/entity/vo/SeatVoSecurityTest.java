package cn.breeze.modules.im.entity.vo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import cn.breeze.common.utils.JsonUtil;
import cn.breeze.modules.im.convert.ImConvertMapper;
import cn.breeze.modules.im.entity.dos.Seat;
import org.junit.jupiter.api.Test;

/**
 * 坐席视图：不泄露密码，且实体 → VO 转换可用。
 *
 * <p>回归背景：`SeatVO` 曾经 `extends Seat`（带 `password`），
 * `SeatServiceImpl.seatVoList` 还用 `(SeatVO) item` 强转 Seat 实例——必然 ClassCastException。
 *
 * @author Bulishi
 */
class SeatVoSecurityTest {

    @Test
    void seatVoMustNotSerializePassword() {
        Seat seat = new Seat();
        seat.setId("seat-1");
        seat.setUsername("kefu01");
        seat.setNickName("客服一号");
        seat.setPassword("seat-secret");
        seat.setMobile("13900002222");

        SeatVO vo = ImConvertMapper.INSTANCE.toSeatVO(seat);
        String json = JsonUtil.toJson(vo);

        assertEquals("kefu01", vo.getUsername());
        assertEquals("客服一号", vo.getNickName());
        assertFalse(json.contains("seat-secret"), "响应里不应出现坐席密码");
        assertFalse(json.contains("password"), "响应里不应出现 password 字段");
    }
}
