DESCRIPTION = "WiFi Scripts and Config files"
LICENSE = "ISC"
LIC_FILES_CHKSUM = "file://${COREBASE}/meta/files/common-licenses/${LICENSE};md5=f3b90e78ea0cffb20bf5cca7947a896d"

FILESEXTRAPATHS_prepend := "${THISDIR}/files:"

inherit update-rc.d
inherit update-alternatives

RDEPENDS_${PN} = "uci"

S = "${WORKDIR}/wifi-scripts"

SRC_URI = "file://qcawifi"

FILES_${PN} += "${baselib}/wifi/*"
FILES_${PN} += "/etc/init.d/*"
FILES_${PN} += "/lib/*"

do_install() {
	install -d ${D}/lib/wifi/
	install -d ${D}/sbin/
	install -m 0755 ${WORKDIR}/qcawifi/qcawifi.sh ${D}/lib/wifi/qcawifi.sh
	install -m 0755 ${WORKDIR}/qcawifi/wifi_try ${D}/lib/wifi/wifi_try
	install -m 0755 ${WORKDIR}/qcawifi/wifi ${D}/sbin/wifi

	install -d ${D}/lib/
	install -m 0755 ${WORKDIR}/qcawifi/read_caldata_to_fs.sh ${D}/lib/read_caldata_to_fs.sh
	install -m 0755 ${WORKDIR}/qcawifi/update_system_params.sh ${D}/lib/update_system_params.sh
	install -m 0755 ${WORKDIR}/qcawifi/update_smp_affinity.sh ${D}/lib/update_smp_affinity.sh

	install -m 0755 -d  ${D}/etc/init.d/
	install -m 0755 ${WORKDIR}/qcawifi/qca-readcaldata.init ${D}/etc/init.d/qca-readcaldata
}

INITSCRIPT_PACKAGES = "qcawifi-scripts"
INITSCRIPT_NAME = "qca-readcaldata"
INITSCRIPT_PARAMS = "start 50 S . stop 50 0 6 1 ."
