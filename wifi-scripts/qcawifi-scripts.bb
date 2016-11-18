DESCRIPTION = "WiFi Scripts and Config files"
LICENSE = "ISC"
LIC_FILES_CHKSUM = "file://${COREBASE}/meta/files/common-licenses/${LICENSE};md5=f3b90e78ea0cffb20bf5cca7947a896d"

FILESEXTRAPATHS_prepend := "${THISDIR}/files:"

S = "${WORKDIR}/wifi-scripts"

SRC_URI = "file://qcawifi"

FILES_${PN} += "${baselib}/wifi/*"

do_install() {
	install -d ${D}/lib/wifi/
	install -d ${D}/sbin/
	install -m 0755 ${WORKDIR}/qcawifi/qcawifi.sh ${D}/lib/wifi/qcawifi.sh
	install -m 0755 ${WORKDIR}/qcawifi/wifi_try ${D}/lib/wifi/wifi_try
	install -m 0755 ${WORKDIR}/qcawifi/wifi ${D}/sbin/wifi
}
