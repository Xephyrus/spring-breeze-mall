import fs from 'node:fs'
for (const p of [
  'backend/buyer-api/src/main/java/cn/lili/controller/live/LiveRoomBuyerController.java',
  'backend/manager-api/src/main/java/cn/lili/controller/manager/live/LiveRoomManagerController.java',
]) {
  let t = fs.readFileSync(p, 'utf8')
  if (!t.includes('import cn.lili.modules.live.entity.vos.LiveRoomVO;')) {
    t = t.replace('import cn.lili.modules.live.entity.vos.LiveRoomDetailVO;', 'import cn.lili.modules.live.entity.vos.LiveRoomDetailVO;\nimport cn.lili.modules.live.entity.vos.LiveRoomVO;')
    fs.writeFileSync(p, t, 'utf8')
    console.log('  ✓ ' + p.split('/').pop())
  }
}
