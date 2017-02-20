DESCRIPTION = "WPA Supplicant Scripts and Config files"
LICENSE = "ISC"
LIC_FILES_CHKSUM = "file://${COREBASE}/meta/files/common-licenses/${LICENSE};md5=f3b90e78ea0cffb20bf5cca7947a896d"

FILESEXTRAPATHS_prepend := "${THISDIR}/files:"

S = "${WORKDIR}/wpasupplicant-scripts"

inherit update-rc.d
inherit update-alternatives

SRC_URI = "file://wpasupplicant"

FILES_${PN} += "${baselib}/wifi/*"
FILES_${PN} += "/etc/init.d/*"
FILES_${PN} += "/etc/config/*"
FILES_${PN} += "/etc/hotplug.d/*"

do_install() {
	install -d ${D}/lib/wifi/
	install -m 0644 ${WORKDIR}/wpasupplicant/wpa_supplicant.sh ${D}/lib/wifi/wpa_supplicant.sh

	install -m 0755 ${WORKDIR}/wpasupplicant/wps-supplicant-update-uci.sh \
	${D}/lib/wifi/wps-supplicant-update-uci

	install -m 0755 -d ${D}/etc/init.d
	install -m 0755 ${WORKDIR}/wpasupplicant/qca-wpa-supplicant.init \
	${D}/etc/init.d/qca-wpasupplicant

	install -m 0755 -d ${D}/etc/hotplug.d/button
	install -m 0644 ${WORKDIR}/wpasupplicant/wps-supplicant-hotplug.sh \
	${D}/etc/hotplug.d/button/52-wps-supplicant

	install -m 0755 -d ${D}/etc/init.d ${D}/etc/config
	install -m 0755 ${WORKDIR}/wpasupplicant/macsec.init ${D}/etc/init.d/macsec
	install -m 0755 ${WORKDIR}/wpasupplicant/macsec.config ${D}/etc/config/macse
}

INITSCRIPT_PACKAGES = "wpasupplicant-scripts"
INITSCRIPT_NAME = "qca-wpasupplicant"
INITSCRIPT_PARAMS = "start 50 S . stop 50 0 6 1 ."
