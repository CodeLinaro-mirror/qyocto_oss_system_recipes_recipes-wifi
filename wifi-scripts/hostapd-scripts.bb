DESCRIPTION = "Hostap Scripts and Config files"
LICENSE = "ISC"
LIC_FILES_CHKSUM = "file://${COREBASE}/meta/files/common-licenses/${LICENSE};md5=f3b90e78ea0cffb20bf5cca7947a896d"
FILESEXTRAPATHS_prepend := "${THISDIR}/files:"

inherit update-rc.d
inherit update-alternatives

S = "${WORKDIR}/hostapd"

SRC_URI = "file://hostapd"

FILES_${PN} += "${baselib}/wifi/*"
FILES_${PN} += "/etc/init.d/*"
FILES_${PN} += "/etc/hotplug.d/*"

do_install() {
	install -d ${D}/lib/wifi/
	install -m 0644  ${WORKDIR}/hostapd/hostapd.sh ${D}/lib/wifi/hostapd.sh

	install -m 0755 -d  ${D}/etc/init.d
	install -m 0755 ${WORKDIR}/hostapd/qca-hostapd.init ${D}/etc/init.d/qca-hostapd

	install -m 0755 -d ${D}/etc/hotplug.d/button
	install -m 0755 ${WORKDIR}/hostapd/wps-hotplug.sh ${D}/etc/hotplug.d/button/50-wps

	install -m 0755 ${WORKDIR}/hostapd/wps-extender-hotplug.sh \
	${D}/etc/hotplug.d/button/54-wps-extender

	install -m 0755 ${WORKDIR}/hostapd/wps-reset-hotplug.sh \
	${D}/etc/hotplug.d/button/51-wps-reset

}

INITSCRIPT_PACKAGES = "hostapd-scripts"
INITSCRIPT_NAME = "qca-hostapd"
INITSCRIPT_PARAMS = "start 70 S . stop 70 0 6 1 ."
