import fs from 'node:fs'
const p = 'backend/buyer-api/src/main/java/cn/lili/controller/goods/GoodsBuyerController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('public ResultMessage<Page<GoodsIndexVO>> searchGoods(GoodsSearchDTO goodsSearchParams, PageVO pageVO) {',
  'public ResultMessage<IPage<GoodsIndexVO>> searchGoods(\n              GoodsSearchDTO goodsSearchParams, PageVO pageVO) {')
if (!t.includes('import com.baomidou.mybatisplus.core.metadata.IPage;')) {
  t = t.replace(/^import /m, 'import com.baomidou.mybatisplus.core.metadata.IPage;\nimport ')
}
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 返回类型改 IPage')
