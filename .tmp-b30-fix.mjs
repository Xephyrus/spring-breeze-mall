import fs from 'node:fs'

// 1) 移除误加的 toImTalkVO（原 ImTalkVO 是 BaseTenantEntity 子类，不在规则范围）
const im = 'backend/framework/src/main/java/cn/lili/modules/im/convert/ImConvertMapper.java'
let it = fs.readFileSync(im, 'utf8')
it = it.replace(/\n    \/\*\*\n     \* IM 会话 → 视图。\n     \*\n     \* @param talk 会话\n     \* @return 会话视图\n     \*\/\n    ImTalkVO toImTalkVO\(ImTalk talk\);\n/, '\n')
it = it.replace("import cn.lili.modules.im.entity.dos.ImTalk;\n", '')
fs.writeFileSync(im, it, 'utf8')
console.log('  ✓ 移除 toImTalkVO')

// 2) 控制器两个方法返回 ImTalkVO（按当前用户视角构造）
const c = 'backend/im-api/src/main/java/cn/lili/controller/im/ImTalkController.java'
let ct = fs.readFileSync(c, 'utf8')
ct = ct.replace('public ResultMessage<ImTalk> get(@PathVariable String id) {', 'public ResultMessage<ImTalkVO> get(@PathVariable String id) {')
ct = ct.replace('return ResultUtil.data(imTalk);', 'return ResultUtil.data(new ImTalkVO(imTalk, getImUserId(currentUser)));')
ct = ct.replace('public ResultMessage<ImTalk> getUser(@PathVariable String uid) {', 'public ResultMessage<ImTalkVO> getUser(@PathVariable String uid) {')
ct = ct.replace('return ResultUtil.data(imTalkService.getTalkByUser(uid));',
  'ImTalk imTalk = imTalkService.getTalkByUser(uid);\n          return ResultUtil.data(imTalk == null ? null : new ImTalkVO(imTalk, getImUserId(currentUser)));')
if (!ct.includes('import cn.lili.modules.im.entity.vo.ImTalkVO;')) {
  ct = ct.replace(/^import /m, 'import cn.lili.modules.im.entity.vo.ImTalkVO;\nimport ')
}
fs.writeFileSync(c, ct, 'utf8')
console.log('  ✓ ImTalkController')
