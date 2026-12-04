# UZ801 Backdoor Evidence Summary

**Date:** 2026-12-04  
**Researcher:** Security Research  

---

## Device Information

| Field | Value |
|-------|-------|
| **IMEI** | 868593071706076 |
| **ICCID** | 89998071100011444347 |
| **MAC** | 5c:a0:02:45:b8:22 |
| **Serial** | 100000017F3682 |
| **Model** | UFI003 |
| **SSID** | 4G-UFI-B822 |
| **Firmware** | UFI003S_V03_ZX_DD_250226 |
| **Android** | 4.4.4 KitKat |
| **Kernel** | 3.10.28 |

---

## C2 Server Infrastructure

| Component | Value |
|-----------|-------|
| **Domain** | imei.elinktek.cn |
| **IP** | 47.98.201.48 |
| **HTTP Port** | 8090 (nginx/1.21.6) |
| **MQTT Port** | 1883 (open) |
| **Hosting** | Alibaba Cloud, Hangzhou, China |
| **ASN** | AS37963 |

---

## Evidence Files

| File | Description |
|------|-------------|
| `device_props.txt` | Full device properties (getprop) |
| `build_prop.txt` | System build properties |
| `c2_traffic.log` | C2 communication logs from logcat |
| `c2_nmap.txt` | Port scan results |
| `ElinkDeviceAuthManager.java` | C2 backdoor source code |
| `ElinkMqttManager.java` | MQTT client source code |
| `InternetState.java` | Command injection vulnerable code |

---

## Confirmed Vulnerabilities

### CRITICAL (CVSS 9.0+)
1. **C2 HTTP Beacon** - Device reports to China every 24h
2. **C2 MQTT Control** - Real-time remote control
3. **Remote Reboot** - Server can reboot device
4. **Remote Factory Reset** - Server can wipe device
5. **Remote Password Change** - Server can change credentials
6. **Command Injection (RCE)** - Shell command execution via web API

### HIGH (CVSS 7.0+)
7. **Network ADB** - Unauthenticated root shell on port 10242
8. **GPS SUPL Tracking** - Location sent to China (221.176.0.55)
9. **AT Command Power Down** - No auth power off
10. **AT Command Factory Reset** - Device reset via AT

### MEDIUM
11. **Speed Limiting** - Remote bandwidth throttling
12. **WeChat WiFi API** - Exposed WiFi control

---

## Proof of Exploitation

### Command Injection RCE
```bash
$ adb shell 'ping -c 1 8.8.8.8;id'
PING 8.8.8.8 (8.8.8.8) 56(84) bytes of data.
uid=0(root) gid=0(root) context=u:r:shell:s0
```

### File Write Confirmation
```
RCE_CONFIRMED_Fri Dec 4 06:00:09 UZT 2026
```

### C2 Communication (from logcat)
```json
{
  "imei": "868593071706076",
  "iccid": "89998071100011444347",
  "deviceSn": "100000017F3682",
  "mac": "5c:a0:02:45:b8:22",
  "loginToken": "ad30413f-c950-4aee-8295-65df443c5650"
}
```

---

## Hardcoded Credentials

| Purpose | Value |
|---------|-------|
| Web Admin | `admin` |
| WiFi PSK | `1234567890` |
| WiFi PSK (alt) | `RERLNK1234567` |
| IMEI Change | `zxcvbn` |
| SIM Switch | `zx` |

---

*Generated: 2026-12-04*
