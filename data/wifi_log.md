# wifi_log.dat 数据说明

- 路径：`data/wifi_log.dat`
- 编码/换行：UTF-8，LF，**无表头**，共 1000 行，每行一条记录
- 分隔符：英文逗号 `,`（字段内部不含逗号，可直接 `line.split(",", -1)`）
- 文件是纯文本，可直接用 Hadoop 的 `TextInputFormat` 读取

## 字段顺序（与图中表格一致）

| 序号 | 字段名 | 类型 | 描述 |
|---|---|---|---|
| 0 | reportTme | long | 记录报告时间戳（13 位毫秒，东八区 2026-12-16 10:00~12:00） |
| 1 | msisdn | String | 手机号码 |
| 2 | apmac | String | AP mac |
| 3 | acmac | String | AC mac |
| 4 | host | String | 访问的网址 |
| 5 | siteType | String | 网址种类（视频/新闻/社交/电商/游戏/搜索） |
| 6 | upPackNum | long | 上行数据包数，单位：个 |
| 7 | downPackNum | long | 下行数据包数，单位：个 |
| 8 | upPayLoad | long | 上行总流量，单位：byte |
| 9 | downPayLoad | long | 下行总流量，单位：byte |
| 10 | httpStatus | String | HTTP Response 的状态 |

示例（第一条）：

```text
1797386400958,13300000007,A0:1B:2C:3D:4E:06,AC:11:22:33:44:03,www.taobao.com,电商,521,6264,118657,4629258,200
```

## 数据特点（方便练习高阶 MapReduce）

- 手机号共 8 个，记录数有意做了倾斜（250/180/140/120/100/80/70/60），可练 TopN、Combiner、数据倾斜处理
- AP 共 8 个、AC 共 4 个，每个 AP 固定归属一个 AC，可练 Join / 按 AC 聚合
- 网址 23 个，分属 6 个 siteType，可练自定义 Partitioner、分组聚合
- httpStatus 包含 200/206/301/302/304/403/404/500，可练过滤、计数、多输出
- 时间戳整体升序，可练按用户/时间窗口的二次排序、TopN
- 流量均为 byte，可练单位换算；上下行流量按站点类型有明显差异

## 解析片段

```java
String[] f = line.split(",", -1); // 共 11 个字段
long reportTme     = Long.parseLong(f[0]);
String msisdn      = f[1];
String apmac       = f[2];
String acmac       = f[3];
String host        = f[4];
String siteType    = f[5];
long upPackNum     = Long.parseLong(f[6]);
long downPackNum   = Long.parseLong(f[7]);
long upPayLoad     = Long.parseLong(f[8]);
long downPayLoad   = Long.parseLong(f[9]);
String httpStatus  = f[10];

long totalPackNum = upPackNum + downPackNum;
long totalBytes   = upPayLoad + downPayLoad;
```
