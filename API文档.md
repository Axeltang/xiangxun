# 香薰设备物联网系统 API 文档

## 目录

- [概述](#概述)
- [通用说明](#通用说明)
- [用户管理](#用户管理)
- [设备管理](#设备管理)
- [香型管理](#香型管理)
- [场景模式](#场景模式)
- [UGC内容](#ugc内容)
- [社区功能](#社区功能)
- [文件上传](#文件上传)
- [WebSocket实时通信](#websocket实时通信)

---

## 概述

香薰设备物联网系统API文档，提供设备控制、香型管理、场景模式、社区互动等功能的接口说明。

### 系统架构

本系统采用Spring Boot + MyBatis Plus + MySQL + MQTT技术栈，支持微信小程序前端访问。

### 基础信息

- **API版本**: 1.0.0
- **基础URL**: `http://localhost:8090/api`
- **认证方式**: JWT Token
- **数据格式**: JSON
- **字符编码**: UTF-8

---

## 通用说明

### 认证机制

系统采用JWT Token进行身份认证，除登录和注册接口外，其他接口均需要在请求头中携带有效的Token。

```http
Authorization: Bearer {token}
```

### 请求格式

所有API请求均使用JSON格式，Content-Type设置为`application/json`。

### 响应格式

所有API响应均采用统一的JSON格式：

```json
{
  "code": 0,         // 状态码，0表示成功，非0表示失败
  "message": "成功",  // 响应消息
  "data": {}         // 响应数据，具体结构根据接口而定
}
```

### 状态码说明

| 状态码 | 说明 |
|--------|------|
| 0 | 成功 |
| 1 | 业务逻辑错误 |
| 401 | 未授权 |
| 403 | 权限不足 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

### 分页参数

列表接口支持分页，参数如下：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | Integer | 否 | 页码，从1开始，默认1 |
| size | Integer | 否 | 每页数量，默认10，最大100 |

### 错误处理

当API调用失败时，系统会返回详细的错误信息，包括错误码和错误描述。

---

## 用户管理

### 用户登录

用户通过微信小程序登录，获取JWT Token。

**接口地址**: `POST /user/login`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| code | String | 是 | 微信登录凭证 |
| userInfo | Object | 否 | 用户信息 |
| userInfo.nickName | String | 否 | 用户昵称 |
| userInfo.avatarUrl | String | 否 | 用户头像URL |

**响应示例**:

```json
{
  "code": 0,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "user": {
      "id": 1,
      "openid": "ox1234567890abcdef",
      "nickname": "香薰爱好者",
      "avatarUrl": "https://example.com/avatar.jpg",
      "gender": 1,
      "phone": "13800138000",
      "createdAt": "2023-06-20T10:30:00"
    }
  }
}
```

### 获取用户信息

获取当前登录用户的详细信息。

**接口地址**: `GET /user/info`

**请求头**:

```
Authorization: Bearer {token}
```

**响应示例**:

```json
{
  "code": 0,
  "message": "成功",
  "data": {
    "id": 1,
    "openid": "ox1234567890abcdef",
    "nickname": "香薰爱好者",
    "avatarUrl": "https://example.com/avatar.jpg",
    "gender": 1,
    "phone": "13800138000",
    "createdAt": "2023-06-20T10:30:00",
    "updatedAt": "2023-06-20T12:00:00"
  }
}
```

### 更新用户信息

更新当前登录用户的信息。

**接口地址**: `PUT /user/info`

**请求头**:

```
Authorization: Bearer {token}
```

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| nickname | String | 否 | 用户昵称 |
| avatarUrl | String | 否 | 用户头像URL |
| gender | Integer | 否 | 性别：0-未知，1-男，2-女 |
| phone | String | 否 | 手机号 |

**响应示例**:

```json
{
  "code": 0,
  "message": "更新成功",
  "data": {
    "id": 1,
    "openid": "ox1234567890abcdef",
    "nickname": "香薰达人",
    "avatarUrl": "https://example.com/new_avatar.jpg",
    "gender": 1,
    "phone": "13900139000",
    "createdAt": "2023-06-20T10:30:00",
    "updatedAt": "2023-06-20T15:30:00"
  }
}
```

---

## 设备管理

### 获取设备列表

获取当前用户绑定的设备列表。

**接口地址**: `GET /device/list`

**请求头**:

```
Authorization: Bearer {token}
```

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | Integer | 否 | 页码，从1开始，默认1 |
| size | Integer | 否 | 每页数量，默认10，最大100 |

**响应示例**:

```json
{
  "code": 0,
  "message": "成功",
  "data": {
    "records": [
      {
        "id": 1,
        "deviceSn": "XX20230620001",
        "deviceName": "客厅香薰机",
        "deviceType": "智能香薰机",
        "firmwareVersion": "1.0.0",
        "status": 1,
        "isConnected": true,
        "createdAt": "2023-06-20T10:30:00",
        "updatedAt": "2023-06-20T12:00:00"
      },
      {
        "id": 2,
        "deviceSn": "XX20230620002",
        "deviceName": "卧室香薰机",
        "deviceType": "智能香薰机",
        "firmwareVersion": "1.0.0",
        "status": 0,
        "isConnected": false,
        "createdAt": "2023-06-20T10:35:00",
        "updatedAt": "2023-06-20T12:05:00"
      }
    ],
    "total": 2,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

### 获取设备详情

获取指定设备的详细信息。

**接口地址**: `GET /device/{id}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | String | 是 | 设备ID或设备序列号 |

**请求头**:

```
Authorization: Bearer {token}
```

**响应示例**:

```json
{
  "code": 0,
  "message": "成功",
  "data": {
    "id": 1,
    "deviceSn": "XX20230620001",
    "deviceName": "客厅香薰机",
    "deviceType": "智能香薰机",
    "firmwareVersion": "1.0.0",
    "status": 1,
    "isConnected": true,
    "createdAt": "2023-06-20T10:30:00",
    "updatedAt": "2023-06-20T12:00:00"
  }
}
```

### 获取设备状态

获取指定设备的实时状态信息。

**接口地址**: `GET /device/{id}/status`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | String | 是 | 设备ID或设备序列号 |

**请求头**:

```
Authorization: Bearer {token}
```

**响应示例**:

```json
{
  "code": 0,
  "message": "成功",
  "data": {
    "deviceId": 1,
    "power": true,
    "pump1Intensity": 50,
    "pump2Intensity": 30,
    "ledBrightness": 70,
    "fanSpeed": 60,
    "currentFragrance": 1,
    "currentScene": 2,
    "remainingTime": 120,
    "updatedAt": "2023-06-20T15:30:00"
  }
}
```

### 发送设备指令

向指定设备发送控制指令。

**接口地址**: `POST /device/{id}/command`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | String | 是 | 设备ID或设备序列号 |

**请求头**:

```
Authorization: Bearer {token}
```

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| command | String | 是 | 指令类型 |
| parameters | Object | 否 | 指令参数，根据指令类型而定 |

**指令类型**:

| 指令类型 | 说明 | 参数 |
|--------|------|------|
| SET_POWER | 设置电源状态 | { "power": true/false } |
| SET_PUMP1 | 设置喷头1强度 | { "intensity": 0-100 } |
| SET_PUMP2 | 设置喷头2强度 | { "intensity": 0-100 } |
| SET_LED | 设置LED亮度 | { "brightness": 0-100 } |
| SET_FAN | 设置风扇速度 | { "speed": 0-100 } |
| SET_FRAGRANCE | 设置香型 | { "fragranceId": 香型ID } |
| SET_SCENE | 设置场景模式 | { "sceneId": 场景ID } |
| SET_TIMER | 设置定时器 | { "minutes": 分钟数 } |

**请求示例**:

```json
{
  "command": "SET_POWER",
  "parameters": {
    "power": true
  }
}
```

**响应示例**:

```json
{
  "code": 0,
  "message": "指令发送成功",
  "data": {
    "commandId": "cmd_123456789",
    "deviceId": 1,
    "command": "SET_POWER",
    "parameters": {
      "power": true
    },
    "status": "sent",
    "sentAt": "2023-06-20T15:30:00"
  }
}
```

---

## 香型管理

### 获取香型列表

获取所有可用的香型列表，支持分类、热度、香调过滤和排序。

**接口地址**: `GET /fragrance/list`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| sort | String | 否 | 排序方式：hot-热度，rating-评分，usage-使用次数 |
| limit | Integer | 否 | 返回数量限制，默认10 |
| category | String | 否 | 香型分类过滤 |

**响应示例**:

```json
{
  "code": 0,
  "message": "成功",
  "data": [
    {
      "id": 1,
      "fragranceName": "薰衣草之夜",
      "description": "舒缓放松的薰衣草香型",
      "story": "源自法国普罗旺斯的薰衣草田...",
      "ingredients": "薰衣草, 洋甘菊, 佛手柑",
      "efficacy": "助眠, 放松, 缓解压力",
      "category": "花草香型",
      "backgroundImage": "https://example.com/lavender_bg.jpg",
      "imageUrl": "https://example.com/lavender.jpg",
      "usageCount": 1250,
      "avgRating": 4.5,
      "ugcCount": 36,
      "hotScore": 9.2,
      "createdAt": "2023-06-20T10:30:00",
      "updatedAt": "2023-06-20T12:00:00"
    },
    {
      "id": 2,
      "fragranceName": "柠檬清晨",
      "description": "清新提神的柠檬香型",
      "story": "来自意大利西西里岛的柠檬...",
      "ingredients": "柠檬, 甜橙, 薄荷",
      "efficacy": "提神, 集中注意力, 净化空气",
      "category": "果香香型",
      "backgroundImage": "https://example.com/lemon_bg.jpg",
      "imageUrl": "https://example.com/lemon.jpg",
      "usageCount": 980,
      "avgRating": 4.3,
      "ugcCount": 24,
      "hotScore": 8.7,
      "createdAt": "2023-06-20T10:35:00",
      "updatedAt": "2023-06-20T12:05:00"
    }
  ]
}
```

### 获取香型详情

获取指定香型的详细信息。

**接口地址**: `GET /fragrance/detail/{id}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 香型ID |

**响应示例**:

```json
{
  "code": 0,
  "message": "成功",
  "data": {
    "id": 1,
    "fragranceName": "薰衣草之夜",
    "description": "舒缓放松的薰衣草香型",
    "story": "源自法国普罗旺斯的薰衣草田，经过精心采摘和蒸馏，保留了最纯粹的薰衣草精华。这款香型融合了薰衣草、洋甘菊和佛手柑，能够帮助您放松身心，改善睡眠质量。",
    "ingredients": "薰衣草, 洋甘菊, 佛手柑",
    "efficacy": "助眠, 放松, 缓解压力",
    "category": "花草香型",
    "backgroundImage": "https://example.com/lavender_bg.jpg",
    "imageUrl": "https://example.com/lavender.jpg",
    "usageCount": 1250,
    "avgRating": 4.5,
    "ugcCount": 36,
    "hotScore": 9.2,
    "createdAt": "2023-06-20T10:30:00",
    "updatedAt": "2023-06-20T12:00:00"
  }
}
```

---

## 场景模式

### 获取官方场景模式列表

获取所有官方预设的场景模式列表。

**接口地址**: `GET /scene-pattern/official`

**响应示例**:

```json
{
  "code": 0,
  "message": "成功",
  "data": [
    {
      "id": 1,
      "patternName": "助眠模式",
      "patternType": "official",
      "description": "舒缓放松，帮助入眠",
      "backgroundImage": "https://example.com/sleep_bg.jpg",
      "parameters": {
        "fragranceId": 1,
        "intensity": 40,
        "ledBrightness": 20,
        "fanSpeed": 30,
        "duration": 480
      },
      "usageCount": 2100,
      "avgRating": 4.7,
      "isActive": 1,
      "createdAt": "2023-06-20T10:30:00",
      "updatedAt": "2023-06-20T12:00:00"
    },
    {
      "id": 2,
      "patternName": "提神模式",
      "patternType": "official",
      "description": "清新提神，提高专注力",
      "backgroundImage": "https://example.com/focus_bg.jpg",
      "parameters": {
        "fragranceId": 2,
        "intensity": 60,
        "ledBrightness": 80,
        "fanSpeed": 70,
        "duration": 120
      },
      "usageCount": 1850,
      "avgRating": 4.5,
      "isActive": 1,
      "createdAt": "2023-06-20T10:35:00",
      "updatedAt": "2023-06-20T12:05:00"
    }
  ]
}
```

### 获取智能推荐场景模式列表

获取基于用户行为智能推荐的场景模式列表。

**接口地址**: `GET /scene-pattern/smart`

**请求头**:

```
Authorization: Bearer {token}
```

**响应示例**:

```json
{
  "code": 0,
  "message": "成功",
  "data": [
    {
      "id": 3,
      "patternName": "阅读时光",
      "patternType": "smart",
      "description": "适合阅读时的环境氛围",
      "backgroundImage": "https://example.com/reading_bg.jpg",
      "parameters": {
        "fragranceId": 3,
        "intensity": 50,
        "ledBrightness": 60,
        "fanSpeed": 40,
        "duration": 180
      },
      "usageCount": 920,
      "avgRating": 4.4,
      "isActive": 1,
      "createdAt": "2023-06-20T10:40:00",
      "updatedAt": "2023-06-20T12:10:00"
    }
  ]
}
```

### 应用场景模式

将指定的场景模式应用到设备上。

**接口地址**: `POST /scene-pattern/{id}/apply`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 场景模式ID |

**请求头**:

```
Authorization: Bearer {token}
```

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| deviceId | String | 是 | 设备ID或设备序列号 |

**请求示例**:

```json
{
  "deviceId": "1"
}
```

**响应示例**:

```json
{
  "code": 0,
  "message": "场景模式应用成功",
  "data": {
    "patternId": 1,
    "deviceId": 1,
    "appliedAt": "2023-06-20T15:30:00"
  }
}
```

---

## UGC内容

### 获取UGC列表

获取用户生成内容列表，支持按场景、用户等条件过滤。

**接口地址**: `GET /ugc/list`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | Integer | 否 | 页码，从1开始，默认1 |
| size | Integer | 否 | 每页数量，默认10，最大100 |
| sceneId | Long | 否 | 场景ID过滤 |
| fragranceId | Long | 否 | 香型ID过滤 |
| sort | String | 否 | 排序方式：latest-最新，hot-最热 |

**响应示例**:

```json
{
  "code": 0,
  "message": "成功",
  "data": {
    "records": [
      {
        "id": 1,
        "userId": 1,
        "title": "薰衣草之夜的助眠体验",
        "content": "昨晚使用了薰衣草之夜香型，睡眠质量明显提升...",
        "category": "体验分享",
        "images": [
          "https://example.com/ugc1_1.jpg",
          "https://example.com/ugc1_2.jpg"
        ],
        "fragranceId": 1,
        "sceneId": 1,
        "likeCount": 24,
        "commentCount": 8,
        "shareCount": 3,
        "isLiked": false,
        "user": {
          "id": 1,
          "nickname": "香薰爱好者",
          "avatarUrl": "https://example.com/avatar1.jpg"
        },
        "fragrance": {
          "id": 1,
          "fragranceName": "薰衣草之夜",
          "imageUrl": "https://example.com/lavender.jpg"
        },
        "createdAt": "2023-06-20T10:30:00",
        "updatedAt": "2023-06-20T12:00:00"
      }
    ],
    "total": 1,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

### 获取场景相关的UGC列表

获取与指定场景相关的UGC内容列表。

**接口地址**: `GET /ugc/scene/{sceneId}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| sceneId | Long | 是 | 场景ID |

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | Integer | 否 | 页码，从1开始，默认1 |
| size | Integer | 否 | 每页数量，默认10，最大100 |

**响应示例**:

```json
{
  "code": 0,
  "message": "成功",
  "data": [
    {
      "id": 1,
      "userId": 1,
      "title": "薰衣草之夜的助眠体验",
      "content": "昨晚使用了薰衣草之夜香型，睡眠质量明显提升...",
      "category": "体验分享",
      "images": [
        "https://example.com/ugc1_1.jpg",
        "https://example.com/ugc1_2.jpg"
      ],
      "fragranceId": 1,
      "sceneId": 1,
      "likeCount": 24,
      "commentCount": 8,
      "shareCount": 3,
      "isLiked": false,
      "user": {
        "id": 1,
        "nickname": "香薰爱好者",
        "avatarUrl": "https://example.com/avatar1.jpg"
      },
      "fragrance": {
        "id": 1,
        "fragranceName": "薰衣草之夜",
        "imageUrl": "https://example.com/lavender.jpg"
      },
      "createdAt": "2023-06-20T10:30:00",
      "updatedAt": "2023-06-20T12:00:00"
    }
  ]
}
```

### 获取用户发布的UGC列表

获取当前用户发布的UGC内容列表。

**接口地址**: `GET /ugc/user`

**请求头**:

```
Authorization: Bearer {token}
```

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | Integer | 否 | 页码，从1开始，默认1 |
| size | Integer | 否 | 每页数量，默认10，最大100 |

**响应示例**:

```json
{
  "code": 0,
  "message": "成功",
  "data": [
    {
      "id": 1,
      "userId": 1,
      "title": "薰衣草之夜的助眠体验",
      "content": "昨晚使用了薰衣草之夜香型，睡眠质量明显提升...",
      "category": "体验分享",
      "images": [
        "https://example.com/ugc1_1.jpg",
        "https://example.com/ugc1_2.jpg"
      ],
      "fragranceId": 1,
      "sceneId": 1,
      "likeCount": 24,
      "commentCount": 8,
      "shareCount": 3,
      "user": {
        "id": 1,
        "nickname": "香薰爱好者",
        "avatarUrl": "https://example.com/avatar1.jpg"
      },
      "fragrance": {
        "id": 1,
        "fragranceName": "薰衣草之夜",
        "imageUrl": "https://example.com/lavender.jpg"
      },
      "createdAt": "2023-06-20T10:30:00",
      "updatedAt": "2023-06-20T12:00:00"
    }
  ]
}
```

### 发布UGC内容

发布新的用户生成内容。

**接口地址**: `POST /ugc`

**请求头**:

```
Authorization: Bearer {token}
```

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| title | String | 是 | 标题 |
| content | String | 是 | 内容 |
| category | String | 否 | 分类 |
| images | Array | 否 | 图片URL列表 |
| fragranceId | Long | 否 | 关联香型ID |
| sceneId | Long | 否 | 关联场景ID |
| privacy | Integer | 否 | 隐私设置：0-公开，1-仅自己可见 |

**请求示例**:

```json
{
  "title": "柠檬清晨的提神体验",
  "content": "今天早上使用了柠檬清晨香型，感觉整个人都清爽了...",
  "category": "体验分享",
  "images": [
    "https://example.com/ugc2_1.jpg"
  ],
  "fragranceId": 2,
  "sceneId": 2,
  "privacy": 0
}
```

**响应示例**:

```json
{
  "code": 0,
  "message": "发布成功",
  "data": {
    "id": 2,
    "userId": 1,
    "title": "柠檬清晨的提神体验",
    "content": "今天早上使用了柠檬清晨香型，感觉整个人都清爽了...",
    "category": "体验分享",
    "images": [
      "https://example.com/ugc2_1.jpg"
    ],
    "fragranceId": 2,
    "sceneId": 2,
    "likeCount": 0,
    "commentCount": 0,
    "shareCount": 0,
    "privacy": 0,
    "createdAt": "2023-06-20T15:30:00",
    "updatedAt": "2023-06-20T15:30:00"
  }
}
```

### 点赞UGC内容

对指定的UGC内容进行点赞或取消点赞。

**接口地址**: `POST /ugc/{id}/like`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | UGC ID |

**请求头**:

```
Authorization: Bearer {token}
```

**响应示例**:

```json
{
  "code": 0,
  "message": "操作成功",
  "data": {
    "ugcId": 1,
    "isLiked": true,
    "likeCount": 25
  }
}
```

---

## 社区功能

### 获取社区横幅列表

获取社区页面的横幅图片列表。

**接口地址**: `GET /community/banners`

**响应示例**:

```json
{
  "code": 0,
  "message": "成功",
  "data": [
    {
      "id": 1,
      "title": "夏日清新系列",
      "imageUrl": "https://example.com/banner1.jpg",
      "linkUrl": "https://example.com/summer",
      "sortOrder": 1,
      "isActive": 1,
      "createdAt": "2023-06-20T10:30:00",
      "updatedAt": "2023-06-20T12:00:00"
    },
    {
      "id": 2,
      "title": "助眠香型推荐",
      "imageUrl": "https://example.com/banner2.jpg",
      "linkUrl": "https://example.com/sleep",
      "sortOrder": 2,
      "isActive": 1,
      "createdAt": "2023-06-20T10:35:00,
      "updatedAt": "2023-06-20T12:05:00"
    }
  ]
}
```

### 获取社区帖子列表

获取社区帖子列表，支持按话题、热度等条件过滤。

**接口地址**: `GET /community/posts`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | Integer | 否 | 页码，从1开始，默认1 |
| size | Integer | 否 | 每页数量，默认10，最大100 |
| topic | String | 否 | 话题过滤 |
| sort | String | 否 | 排序方式：latest-最新，hot-最热 |

**响应示例**:

```json
{
  "code": 0,
  "message": "成功",
  "data": {
    "records": [
      {
        "id": 1,
        "userId": 1,
        "title": "分享我的香薰使用心得",
        "content": "使用香薰产品已经有半年了，想和大家分享一下我的心得...",
        "images": [
          "https://example.com/post1_1.jpg"
        ],
        "topic": "使用心得",
        "likeCount": 36,
        "commentCount": 12,
        "shareCount": 5,
        "user": {
          "id": 1,
          "nickname": "香薰达人",
          "avatarUrl": "https://example.com/avatar1.jpg"
        },
        "createdAt": "2023-06-20T10:30:00",
        "updatedAt": "2023-06-20T12:00:00"
      }
    ],
    "total": 1,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

### 获取帖子详情

获取指定帖子的详细内容和评论。

**接口地址**: `GET /community/posts/{id}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 帖子ID |

**响应示例**:

```json
{
  "code": 0,
  "message": "成功",
  "data": {
    "id": 1,
    "userId": 1,
    "title": "分享我的香薰使用心得",
    "content": "使用香薰产品已经有半年了，想和大家分享一下我的心得...",
    "images": [
      "https://example.com/post1_1.jpg"
    ],
    "topic": "使用心得",
    "likeCount": 36,
    "commentCount": 12,
    "shareCount": 5,
    "user": {
      "id": 1,
      "nickname": "香薰达人",
      "avatarUrl": "https://example.com/avatar1.jpg"
    },
    "comments": [
      {
        "id": 1,
        "postId": 1,
        "userId": 2,
        "content": "感谢分享，很有帮助！",
        "user": {
          "id": 2,
          "nickname": "香薰新手",
          "avatarUrl": "https://example.com/avatar2.jpg"
        },
        "createdAt": "2023-06-20T11:00:00"
      }
    ],
    "createdAt": "2023-06-20T10:30:00",
    "updatedAt": "2023-06-20T12:00:00"
  }
}
```

### 发布社区帖子

发布新的社区帖子。

**接口地址**: `POST /community/posts`

**请求头**:

```
Authorization: Bearer {token}
```

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| title | String | 是 | 标题 |
| content | String | 是 | 内容 |
| images | Array | 否 | 图片URL列表 |
| topic | String | 否 | 话题 |

**请求示例**:

```json
{
  "title": "如何选择适合自己的香型",
  "content": "选择香型是一件很个人化的事情，我想分享一下我的选择标准...",
  "images": [
    "https://example.com/post2_1.jpg",
    "https://example.com/post2_2.jpg"
  ],
  "topic": "香型选择"
}
```

**响应示例**:

```json
{
  "code": 0,
  "message": "发布成功",
  "data": {
    "id": 2,
    "userId": 1,
    "title": "如何选择适合自己的香型",
    "content": "选择香型是一件很个人化的事情，我想分享一下我的选择标准...",
    "images": [
      "https://example.com/post2_1.jpg",
      "https://example.com/post2_2.jpg"
    ],
    "topic": "香型选择",
    "likeCount": 0,
    "commentCount": 0,
    "shareCount": 0,
    "createdAt": "2023-06-20T15:30:00",
    "updatedAt": "2023-06-20T15:30:00"
  }
}
```

### 评论帖子

对指定帖子进行评论。

**接口地址**: `POST /community/posts/{id}/comments`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 帖子ID |

**请求头**:

```
Authorization: Bearer {token}
```

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| content | String | 是 | 评论内容 |

**请求示例**:

```json
{
  "content": "写得很好，学到了很多！"
}
```

**响应示例**:

```json
{
  "code": 0,
  "message": "评论成功",
  "data": {
    "id": 2,
    "postId": 1,
    "userId": 1,
    "content": "写得很好，学到了很多！",
    "user": {
      "id": 1,
      "nickname": "香薰爱好者",
      "avatarUrl": "https://example.com/avatar1.jpg"
    },
    "createdAt": "2023-06-20T15:30:00"
  }
}
```

---

## 文件上传

### 上传图片

上传图片文件，返回图片访问URL。

**接口地址**: `POST /upload/image`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| file | File | 是 | 图片文件，支持jpg、png等格式 |

**请求头**:

```
Content-Type: multipart/form-data
Authorization: Bearer {token}
```

**响应示例**:

```json
{
  "code": 0,
  "message": "上传成功",
  "data": "http://localhost:8090/api/uploads/abc123def456.jpg"
}
```

---

## WebSocket实时通信

### 连接WebSocket

建立WebSocket连接，用于实时接收设备状态更新和系统通知。

**连接地址**: `ws://localhost:8090/ws/device/{deviceId}`

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| deviceId | String | 是 | 设备ID或设备序列号 |

**请求头**:

```
Authorization: Bearer {token}
```

### 消息格式

客户端与服务端之间的消息采用JSON格式：

**设备状态更新消息**:

```json
{
  "type": "device_status",
  "deviceId": "1",
  "data": {
    "power": true,
    "pump1Intensity": 50,
    "pump2Intensity": 30,
    "ledBrightness": 70,
    "fanSpeed": 60,
    "currentFragrance": 1,
    "currentScene": 2,
    "remainingTime": 120,
    "updatedAt": "2023-06-20T15:30:00"
  },
  "timestamp": "2023-06-20T15:30:00"
}
```

**系统通知消息**:

```json
{
  "type": "notification",
  "title": "香薰机提醒",
  "content": "您的香薰机已工作完成",
  "data": {
    "deviceId": "1",
    "action": "completed"
  },
  "timestamp": "2023-06-20T15:30:00"
}
```

---

## 更新日志

### v1.0.0 (2023-06-20)

- 初始版本发布
- 实现用户管理、设备管理、香型管理等核心功能
- 支持UGC内容和社区功能
- 提供WebSocket实时通信

---

## 联系方式

- **项目名称**: 香薰设备物联网系统
- **开发团队**: xiangxun
- **联系邮箱**: info@xiangxun.com
- **官方网站**: https://www.xiangxun.com