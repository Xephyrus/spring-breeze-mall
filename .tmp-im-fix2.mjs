import fs from 'node:fs'
const p = 'backend/im-api/src/main/java/cn/lili/controller/im/ImMessageController.java'
let t = fs.readFileSync(p, 'utf8')
t = t.replace('List<ImMessage> data = imMessageService.getList(messageQueryParams);\n          return ResultUtil.data(data);',
  'List<ImMessage> data = imMessageService.getList(messageQueryParams);\n          return ResultUtil.data(data.stream()\n                  .map(ImConvertMapper.INSTANCE::toImMessageVO)\n                  .collect(java.util.stream.Collectors.toList()));')
fs.writeFileSync(p, t, 'utf8')
console.log('  ✓ 历史消息转换')
