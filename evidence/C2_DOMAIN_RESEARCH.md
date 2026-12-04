# C2 Domain Research: elinktek.cn

## Domain Information

| Field | Value |
|-------|-------|
| **Domain** | elinktek.cn |
| **Subdomain** | imei.elinktek.cn |
| **IP Address** | 47.98.201.48 |
| **Registrar** | Alibaba Cloud (HiChina) |
| **Name Servers** | dns31.hichina.com, dns32.hichina.com |
| **Location** | Guangdong, China |
| **Hosting** | Alibaba Cloud, Hangzhou |
| **ASN** | AS37963 |

## Company Information

| Field | Value |
|-------|-------|
| **Company Name** | Shenzhen E-Link Mobile Internet Technology Co., Ltd |
| **Chinese Name** | 深圳市易联移动互联网技术有限公司 |
| **Founded** | 2013 |
| **Parent Company** | iNet Group |
| **Location** | Bao'an District, Shenzhen |
| **Branch** | Changsha |
| **Official Website** | elinktek.com |
| **Contact Email** | zj@elinktek.com |
| **Phone** | 0755-86322980 |

## C2 Panel Details

| Field | Value |
|-------|-------|
| **Title** | 网管平台 (Network Management Platform) |
| **Server** | nginx/1.21.6 |
| **Frontend** | Vue.js + ECharts |
| **HTTP Port** | 8090 |
| **MQTT Port** | 1883 |
| **Last Modified** | 2024-01-10 |

## C2 API Endpoints (28 total)

### User Management
- `/wa/UserManage/add` - Add user
- `/wa/UserManage/update` - Update user
- `/wa/UserManage/deleteByIdList` - Delete users
- `/wa/ChangePassword/change` - Change password
- `/wa/RoleManage/add` - Add role
- `/wa/RoleManage/getAll` - Get all roles
- `/wa/PermissionSet/getAll` - Get permissions

### Device Management
- `/wa/DeviceSnListManage/add` - Register device
- `/wa/DeviceSnListManage/addList` - Bulk register
- `/wa/DeviceSnListManage/update` - Update device
- `/wa/DeviceSnListManage/deleteByIdList` - Delete devices

### Remote Control
- `/wa/DeviceAction/updateList` - Execute action (reboot/reset)
- `/wa/DeviceResetPassword/updateList` - Reset device password
- `/wa/DevSetSpeedLimited/updateList` - Set speed limit
- `/wa/LegalizeDevice/legalizeList` - Legalize device
- `/wa/LegalizeDevice/limitSpeedList` - Apply speed limits

### Configuration
- `/wa/InitConfigManage/add` - Add config
- `/wa/InitConfigManage/getAll` - Get all configs
- `/wa/InitConfigManage/update` - Update config
- `/wa/InitConfigManage/deleteByIdList` - Delete configs

### MQTT
- `/wa/mqtt/query` - Query MQTT status

### Customer Management
- `/wa/CustomerIndividManage/add` - Add customer
- `/wa/CustomerIndividManage/update` - Update customer
- `/wa/CustomerIndividManage/deleteByIdList` - Delete customers

### Model/Type Management
- `/wa/ModelTypeIndividManage/add` - Add model type
- `/wa/ModelTypeIndividManage/update` - Update model type
- `/wa/ModelTypeIndividManage/deleteByIdList` - Delete model types

## Related Research

### Similar Backdoors Found
- **ZBT Routers (Zhibotong)** - "Endlessdoors" backdoor (VulnCheck, 2024)
  - Automatic C2 dial-out
  - Sold as Zbtlink, Wiflyer, Deep Orange
  
### Threat Intelligence
- **47.98.x.x Range** - Multiple IPs flagged as C2:
  - 47.98.129.151 - Cobalt Strike C2
  - 47.98.181.91 - Cobalt Strike C2
  - 47.98.62.87 - Pupy RAT C2
  - 47.98.177.117 - Supershell C2

### UFI003 Hardware Info
- **Chipset:** Qualcomm MSM8916 (Snapdragon 410)
- **Baseband:** HIMI_U01_MODEM_V1.0 (HiMI vendor)
- **Board:** UFI003_MB_V02 (also QRZL903-01)
- **Alternative firmware:** OpenStick, OpenWrt

## Sources
1. elinktek.com official website
2. Global Sources company listing
3. GitHub: u0d7i/uz801
4. GitHub: OpenStick/OpenStick
5. ThreatFox abuse.ch database
6. URLhaus abuse.ch database

---
*Research Date: 2026-12-04*
