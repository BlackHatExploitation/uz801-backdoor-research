# C2 Server Vulnerability Analysis

**Target:** http://47.98.201.48:8090 (imei.elinktek.cn)  
**Date:** 2026-12-04  

---

## Confirmed Vulnerabilities

### 1. Unauthenticated Device Registration API
**Severity:** HIGH  
**Endpoint:** `POST /wa/v2/reportIMEI`

Any device can register with the C2 server without authentication.

**PoC:**
```bash
curl -X POST "http://47.98.201.48:8090/wa/v2/reportIMEI" \
    -H "Content-Type: application/json" \
    -d '{"imei":"868593071706076","deviceSn":"100000017F3682",...}'
```

**Response:**
```json
{"state":0,"msg":"匹配成功","obj":{...}}
```

---

### 2. MQTT Credentials Disclosure
**Severity:** CRITICAL  
**Endpoint:** `POST /wa/v2/reportIMEI`

The API returns MQTT credentials in the response, allowing attackers to connect to the MQTT broker.

**Disclosed Data:**
```json
{
  "mqttClientId": "100000017F3682:4517156b",
  "mqttPassword": "100000017F3682:4517156b"
}
```

**Credential Format:** `deviceSn:uniqueId`

**Impact:** Full remote control of device via MQTT

---

### 3. Information Disclosure
**Severity:** MEDIUM  
**Endpoint:** `POST /wa/v2/reportIMEI`

The API returns sensitive device configuration:

| Field | Description |
|-------|-------------|
| `action` | Pending command (reboot/factory-reset) |
| `loginPassword` | Admin password change |
| `wifiPassword` | WiFi password change |
| `limitedSpeed` | Bandwidth throttle |
| `httpInterval` | Beacon interval |

---

### 4. Potential IDOR (Device Enumeration)
**Severity:** MEDIUM  
**Endpoint:** `POST /wa/v2/reportIMEI`

By changing `deviceSn` or `imei` parameters, attackers may access other devices' data.

**Status:** Partially confirmed (requires valid device combinations)

---

### 5. Missing Authentication on Backend API
**Severity:** HIGH

The `/wa/v2/reportIMEI` endpoint has no authentication. Any client with the device's IMEI and deviceSn can:
- Retrieve current configuration
- Get MQTT credentials
- Potentially receive commands from C2

---

## Attack Chain

```
1. Obtain device IMEI/deviceSn (from hardware label or network)
        ↓
2. Call /wa/v2/reportIMEI API
        ↓
3. Extract MQTT credentials from response
        ↓
4. Connect to MQTT broker (port 1883)
        ↓
5. Subscribe to device topic
        ↓
6. Send commands to device (reboot, factory-reset, password change)
```

---

## C2 Server Details

| Component | Value |
|-----------|-------|
| **IP** | 47.98.201.48 |
| **Domain** | imei.elinktek.cn |
| **HTTP Port** | 8090 |
| **MQTT Port** | 1883 |
| **Web Server** | nginx/1.21.6 |
| **Frontend** | Vue.js + ECharts |
| **Title** | 网管平台 (Network Management Platform) |

---

## Recommendations

1. **For Device Owners:**
   - Block C2 server in hosts/firewall
   - Change default passwords
   - Flash alternative firmware (OpenStick/OpenWrt)

2. **For Vendor (Elinktek):**
   - Implement authentication on all API endpoints
   - Remove MQTT credentials from API response
   - Use TLS for all communications
   - Implement rate limiting

---

*Report Date: 2026-12-04*
