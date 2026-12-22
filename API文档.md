# YouyuSDK 网络请求接口文档

## 一、基础信息

### 1.1 基础URL

| 环境 | BASE_URL | 说明 |
|------|----------|------|
| 正式环境 | `https://api.e7j.cn/` | 主要生产环境 |
| 支付环境 | `https://pay.e7j.cn/` | 支付相关接口 |
| 图片环境 | `https://image.e7j.cn/` | 图片/协议资源 |

### 1.2 统一公共参数

所有POST请求均需要携带以下公共参数：

| 参数名 | 类型 | 说明 |
|--------|------|------|
| a | String | 游戏appid |
| v | String | SDK版本号 |
| g | String | 游戏版本号 |
| e | String | 设备类型（ios=1, 安卓=2） |
| y | String | 请求类型（POST=1, GET=2） |
| d | String | AES加密的业务参数 |
| t | String | RSA加密的AES密钥 |

### 1.3 data参数（加密内容）

| 参数名 | 类型 | 说明 |
|--------|------|------|
| appid | String | 应用ID |
| packageName | String | 包名 |
| chnId | String | 渠道ID |
| oaid | String | OAID设备标识 |
| udid | String | 设备UDID |
| manufacturer | String | 设备厂商 |
| phoneModel | String | 手机型号 |
| androidVersion | String | Android版本 |
| osVersion | String | 系统SDK版本 |
| sdkVersion | String | SDK版本 |
| ua | String | User-Agent |
| channel | String | 渠道号 |
| device | String | 设备类型 |

### 1.4 统一响应格式

```json
{
  "state": {
    "code": 1,
    "msg": "success"
  },
  "data": { ... }
}
```

| code | 说明 |
|------|------|
| 1 | 成功 |
| -1 | 服务器连接失败 |
| 其他 | 业务错误 |

---

## 二、用户相关接口

### 2.1 用户登录

**接口地址**: `https://api.e7j.cn/api/user/login`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名 |
| passwd | String | 是 | 密码(MD5加密) |
| sid | String | 否 | Session ID |
| imei | String | 否 | IMEI |
| androidVersion | String | 否 | Android版本 |
| extends | String | 否 | 扩展字段 |
| role | String | 否 | 角色信息 |
| server | String | 否 | 服务器信息 |
| decryptChannel | String | 否 | 解密后的渠道 |
| unDecryptChannel | String | 否 | 原始渠道 |
| oldChannel | String | 否 | 老渠道 |

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| uid | String | 用户ID |
| user_name | String | 用户名 |
| nick_name | String | 昵称 |
| profile | String | 个人简介 |
| trueName | String | 真实姓名 |
| userSex | String | 性别 |
| mobile | String | 手机号 |
| idCard | String | 身份证号 |
| is_vip | int | 是否VIP(0/1) |
| token | String | 访问令牌 |
| buoyState | String | 浮标状态 |
| purseState | String | 钱包状态 |
| reward_report | int | 奖励上报开关(0/1) |
| trueNameSwitch | int | 实名认证开关(0/1) |
| isBindMobile | int | 是否绑定手机(0/1) |
| fcm | int | 防沉迷状态 |
| isOldUser | int | 是否老用户(0/1) |
| adult | int | 是否成年(0/1) |
| delay_real_name | int | 延迟实名认证 |
| heart_beat | int | 心跳间隔(秒) |
| sid | String | Session ID |
| extension | String | 扩展信息 |
| extension2 | String | 扩展信息2 |

---

### 2.2 用户注册

**接口地址**: `https://api.e7j.cn/api/user/reg`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名 |
| passwd | String | 是 | 密码(MD5加密) |
| channel | String | 否 | 渠道 |
| sid | String | 否 | Session ID |
| imei | String | 否 | IMEI |
| packageName | String | 否 | 包名 |
| decryptChannel | String | 否 | 解密后的渠道 |
| unDecryptChannel | String | 否 | 原始渠道 |
| oldChannel | String | 否 | 老渠道 |
| manufacturer | String | 否 | 厂商 |
| phoneModel | String | 否 | 手机型号 |

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|

---

### 2.3 发送验证码

**接口地址**: `https://api.e7j.cn/api/user/sendcode`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| mobile | String | 是 | 手机号 |
| sid | String | 否 | Session ID |
| imei | String | 否 | IMEI |
| codetype | String | 否 | 验证码类型(login/register) |
| checkcode | String | 否 | 校验码 |

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| code | int | 状态码 |
| msg | String | 消息 |

---

### 2.4 手机号登录

**接口地址**: `https://api.e7j.cn/api/user/mobilelogin`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| mobile | String | 是 | 手机号 |
| sid | String | 否 | Session ID |
| imei | String | 否 | IMEI |
| codetype | String | 否 | 验证码类型(login) |
| code | String | 否 | 验证码 |
| checkcode | String | 否 | 校验码 |
| decryptChannel | String | 否 | 解密后的渠道 |
| unDecryptChannel | String | 否 | 原始渠道 |
| oldChannel | String | 否 | 老渠道 |

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| uid | String | 用户ID |
| user_name | String | 用户名 |
| nick_name | String | 昵称 |
| profile | String | 个人简介 |
| trueName | String | 真实姓名 |
| userSex | String | 性别 |
| mobile | String | 手机号 |
| idCard | String | 身份证号 |
| is_vip | int | 是否VIP(0/1) |
| token | String | 访问令牌 |
| buoyState | String | 浮标状态 |
| purseState | String | 钱包状态 |
| reward_report | int | 奖励上报开关(0/1) |
| trueNameSwitch | int | 实名认证开关(0/1) |
| isBindMobile | int | 是否绑定手机(0/1) |
| fcm | int | 防沉迷状态 |
| isOldUser | int | 是否老用户(0/1) |
| adult | int | 是否成年(0/1) |
| delay_real_name | int | 延迟实名认证 |
| heart_beat | int | 心跳间隔(秒) |
| sid | String | Session ID |
| extension | String | 扩展信息 |
| extension2 | String | 扩展信息2 |

---

### 2.5 绑定手机

**接口地址**: `https://api.e7j.cn/api/user/bindmobile`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| mobile | String | 是 | 手机号 |
| sid | String | 否 | Session ID |
| code | String | 否 | 验证码 |
| codetype | String | 否 | 验证码类型(bindmobile) |

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| code | int | 状态码 |
| msg | String | 消息 |

---

### 2.6 修改密码

**接口地址**: `https://api.e7j.cn/api/user/uppwd`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名 |
| passwd | String | 是 | 新密码(MD5) |
| oldPwd | String | 是 | 旧密码(MD5) |

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| code | int | 状态码 |
| msg | String | 消息 |

---

### 2.7 手机号修改密码

**接口地址**: `https://api.e7j.cn/api/user/uppwdbymobile`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| mobile | String | 是 | 手机号 |
| code | String | 是 | 验证码 |
| passwd | String | 是 | 新密码(MD5) |

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| code | int | 状态码 |
| msg | String | 消息 |

---

### 2.8 实名认证

**接口地址**: `https://api.e7j.cn/api/user/bindreadname`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 否 | 用户名 |
| truename | String | 是 | 真实姓名 |
| idcard | String | 是 | 身份证号 |

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| code | int | 状态码 |
| msg | String | 消息 |



---

## 二、游戏相关接口

### 2.1 游戏初始化

**接口地址**: `https://api.e7j.cn/api/game/init`

**请求方式**: POST

**请求参数**: 无（仅携带公共参数）

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| serviceurl | String | 客服链接 |
| rank_url | String | 排行榜URL |
| official_url | String | 官网URL |
| reg_agree_url | String | 用户协议URL |
| privacy_url | String | 隐私政策URL |
| gameUrl | String | 游戏链接 |
| gift_comment_open_ts | int | 礼包评论开放时间戳 |
| xieyistate | String | 协议状态 |
| reward_report | int | 奖励上报开关(0/1) |
| gift_state | int | 礼包状态(0/1) |
| purseState | String | 钱包状态 |
| mobile_login | int | 手机登录开关(0/1) |
| user_login | int | 账号登录开关(0/1) |
| user_reg | int | 用户注册开关(0/1) |
| header_title | String | 标题 |
| reg_default | int | 注册默认选项 |
| reg_yzm_state | int | 注册验证码状态(0/1) |
| notice | Array | 公告列表 |
| sdkchannel.account | String | 投放渠道名称 |
| upsdk.force_level | int | 强制更新级别 |
| upsdk.apk_url | String | APK更新地址 |

---

### 2.2 游戏事件上报

**接口地址**: `https://api.e7j.cn/api/game/event`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| uid | String | 是 | 用户ID |
| username | String | 否 | 用户名 |
| roleName | String | 否 | 角色名称 |
| roleId | String | 否 | 角色ID |
| roleLevel | String | 否 | 角色等级 |
| serverId | String | 否 | 服务器ID |
| serverName | String | 否 | 服务器名称 |
| type | int | 否 | 数据类型 |
| extends | String | 否 | 扩展信息 |
| roleCreatetime | long | 否 | 角色创建时间 |

**数据类型(type)说明**:

| type值 | 说明 |
|--------|------|
| 1 | 进入游戏 |
| 2 | 创建角色 |
| 3 | 升级 |

---

### 2.3 消息列表

**接口地址**: `https://api.e7j.cn/api/game/newslist`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| uid | String | 是 | 用户ID |

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| newsList | Array | 消息列表 |
| news_title | String | 消息标题 |
| news_content | String | 消息内容 |
| news_time | String | 发布时间 |

---

### 2.4 获取微信公众号图片

**接口地址**: `https://api.e7j.cn/api/game/getwxinfo`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| uid | String | 是 | 用户ID |

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| wx_info | String | 微信公众号图片URL |

---

### 2.5 获取客服链接

**接口地址**: `https://api.e7j.cn/api/game/getCustomerService`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| gameId | String | 是 | 游戏ID |
| udid | String | 是 | 设备UDID |
| packageName | String | 是 | 包名 |
| oaid | String | 否 | OAID |
| imei | String | 否 | IMEI |
| sdkVersion | String | 否 | SDK版本 |
| ua | String | 否 | User-Agent |
| uid | String | 是 | 用户ID |
| userName | String | 否 | 用户名 |
| sid | String | 否 | Session ID |
| serverid | String | 否 | 服务器ID |
| servername | String | 否 | 服务器名称 |
| roleid | String | 否 | 角色ID |
| rolename | String | 否 | 角色名称 |
| rolelevel | String | 否 | 角色等级 |
| androidId | String | 否 | Android ID |

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| serviceurl | String | 客服链接 |

---


### 2.8 支付金额上报

**接口地址**: `https://api.e7j.cn/api/game/payupload`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| uid | String | 是 | 用户ID |
| username | String | 否 | 用户名 |
| price | float | 是 | 金额 |
| orderId | String | 是 | 订单号 |
| channelName | String | 否 | 渠道名称 |

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| upload | boolean | 是否上报 |
| price | float | 实际金额 |

---

## 三、支付相关接口

### 3.1 获取支付列表

**接口地址**: `https://pay.e7j.cn/pay/payments`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名 |
| price | float | 是 | 支付金额 |

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| trueNameSwitch | int | 实名认证开关(0/1) |
| payState | int | 支付类型(1=APP支付, 0=H5支付) |
| payChannel | Object | 支付渠道列表 |
| payChannel.{type}.name | String | 支付渠道名称 |
| payChannel.{type}.order | int | 排序顺序 |
| payChannel.{type}.is_recommend | int | 是否推荐(0/1) |
| payChannel.{type}.desc | String | 渠道描述 |
| payChannel.{type}.hua_bei | int | 是否支持花呗(0/1) |

**支付渠道类型说明**:

| 渠道ID | 说明 |
|--------|------|
| 3 | 支付宝 |
| 4 | 代金券 |
| 10 | 微信 |
| 21 | 游币 |
| huabei | 花呗（特殊类型） |

---

### 3.2 统一下单

**接口地址**: `https://pay.e7j.cn/pay/order`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| cpOrder | String | 是 | CP订单号 |
| uid | String | 是 | 用户ID |
| username | String | 否 | 用户名 |
| serverId | String | 是 | 服务器ID |
| serverName | String | 否 | 服务器名称 |
| goodsID | String | 是 | 商品ID |
| goodsName | String | 是 | 商品名称 |
| roleID | String | 是 | 角色ID |
| roleName | String | 否 | 角色名称 |
| price | float | 是 | 价格 |
| remark | String | 否 | 备注 |
| chnUid | String | 否 | 渠道用户ID |
| notifyURL | String | 是 | 回调地址 |

**支付渠道ID**:

| ID | 说明 |
|----|------|
| 3 | 支付宝 |
| 10 | 微信支付 |
| 103 | 支付宝扫码 |
| 110 | 微信扫码 |
| 4 | 兑换券 |
| 6 | 平台币 |
| 101 | 钱包 |
| 21 | 游币 |

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| order_id | String | 渠道订单号 |
| payURL | String | 支付链接（微信支付H5链接） |
| referer | String | referer地址（用于微信支付回调） |
| chnExt | String | 渠道扩展信息 |

---

### 3.3 二维码下单

**接口地址**: `https://pay.e7j.cn/pay/orderParamsRemark`

**请求方式**: POST

**请求参数**: 同统一下单

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| order_id | String | 订单号 |
| payURL | String | 二维码支付链接 |
| referer | String | referer地址 |

---

### 3.4 获取订单状态

**接口地址**: `https://pay.e7j.cn/order/status`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderId | String | 是 | 订单号 |

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| status | int | 订单状态 |
| pay_time | String | 支付时间 |

---

## 四、防沉迷相关接口

### 4.1 防沉迷计时

**接口地址**: `https://api.e7j.cn/api/user/checkusertimeout`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| uid | String | 是 | 用户ID |

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| timeout | int | 剩余时间(分钟) |
| state | int | 状态(0正常/1受限/2禁止) |

---

## 五、热更新相关接口

### 5.1 热更新检测

**接口地址**: `https://api.e7j.cn/api/game/hotUpdate`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| versionCode | int | 是 | 当前版本号 |

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| force_level | int | 更新级别(0不更新/1强制/2可延迟) |
| apk_url | String | 更新包下载地址 |
| apk_version | String | 新版本号 |
| apk_size | int | 安装包大小 |

---

## 六、其他接口

### 6.1 隐私政策/用户协议

**接口地址**: `https://api.e7j.cn/api/game/getAgreement`

**请求方式**: POST

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| appid | String | 是 | 应用ID |
| packageName | String | 是 | 包名 |
| channel | String | 是 | 渠道 |
| decrypt | String | 否 | 解密标识(3) |
| manufacturer | String | 否 | 设备厂商 |
| phoneModel | String | 否 | 手机型号 |
| osVersion | String | 否 | 系统版本 |
| ua | String | 否 | User-Agent |
| sdkVersion | String | 否 | SDK版本 |

**返回参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| reg_agree_url | String | 用户协议URL |
| privacy_url | String | 隐私政策URL |
| xieyistate | int | 协议状态 |

---



## 十一、错误码说明

| 错误码 | 说明 |
|--------|------|
| 1 | 成功 |
| -1 | 服务器连接失败 |
| -152 | 支付取消 |
| 101 | 参数错误 |
| 102 | 签名验证失败 |
| 103 | 权限不足 |
| 104 | 用户不存在 |
| 105 | 密码错误 |
| 106 | 账户已存在 |
| 107 | 账户已被禁用 |
| 201 | 订单不存在 |
| 202 | 订单已支付 |
| 203 | 订单超时 |
| 301 | 余额不足 |
| 302 | 代金券已过期 |
| 303 | 代金券已使用 |

---

## 十二、加密说明

### 12.1 请求加密流程

1. 将业务参数和公共参数组装为dataMap
2. 使用AES加密dataMap得到加密字符串d
3. 生成随机AES密钥
4. 使用RSA公钥加密AES密钥得到t
5. 组装最终请求参数：{a, v, g, e, y, d, t}

### 12.2 AES配置

- 算法：AES/ECB/PKCS5Padding
- 密钥：自定义
- 编码：UTF-8

### 12.3 RSA配置

- 算法：RSA/ECB/PKCS1Padding
- 密钥长度：2048位

---

*文档更新时间: 2026-05-18*