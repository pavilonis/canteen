# Canteen

## Current build and deployment

Use a standard JDK 25 and Maven 3.9.x. JavaFX is a Maven dependency; a JavaFX-bundled JRE is not required.
Build on the deployment platform so Maven selects the correct JavaFX native libraries.

```bash
mvn clean verify
java --enable-native-access=ALL-UNNAMED -jar target/canteen-1.5-SNAPSHOT.jar
```

The application expects a desktop/graphical session and a connected serial scanner configured in
`app.properties` in the working directory. Retain the existing deployment and settings until the new
package is tested on the actual device. A 64-bit OS and compatible Java 25/JavaFX runtime are required
for the Raspberry Pi deployment; the older ARM32 setup below is historical and does not apply to
the new build.

## Historical installation (Java 11 / ARM32)

## Raspberry Pi installation

Download **Raspberry Pi OS Lite** image and write/burn it to SD card   (in my case filename was _2021-05-07-raspios-buster-armhf-lite.img_)  
  
Start raspberry.  
Login with pi:raspberry  
Run commands:  
`sudo apt-get update`  
`sudo apt-get upgrade`  

Install packages needed for displaying UI elements:  
`sudo apt install xorg`

`sudo raspi-config`  
Enable SSH access in **Interface Options -> SSH**   
Change default password in **System Options -> password**  

[Download **Bellsoft Liberica JRE 11 ARM32 FULL**](https://download.bell-sw.com/java/11.0.12+7/bellsoft-jre11.0.12+7-linux-arm32-vfp-hflt-full.deb)  
Install it by running `sudo apt install ./package-file-name.deb`  

create `/opt/canteen` directory and place there configuration file `app.properties` containing properties (change values):  
```
api.auth.username=admin
api.auth.password=admin
api.uri=http://localhost:8080/rest/eating
scanner.port.name=COM3
```

Build project JAR file by running maven `clean` and `package` commands.  
Copy created *.jar file from project's target directory into raspberry pi's /opt/canteen/  

Create systemd service:  
`sudo nano /lib/systemd/system/canteen.service`  

paste the following file contents:
```
[Unit]
Description=Canteen JavaFX application
After=multi-user.target

[Service]
WorkingDirectory=/opt/canteen
ExecStart=sudo java -Dglass.platform=Monocle -jar canteen-1.5.jar

[Install]
WantedBy=multi-user.target   
```

`sudo systemctl daemon-reload`  

Enable application automatic startup  
`sudo systemctl enable canteen.service`  

Save and restart application  
`sudo reboot now`  
