DESCRIPTION = "WiFi Scripts and Config files"
LICENSE = "ISC"
LIC_FILES_CHKSUM = "file://${COREBASE}/meta/files/common-licenses/${LICENSE};md5=f3b90e78ea0cffb20bf5cca7947a896d"

FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

#FILESPATH =+ "${TOPDIR}/../wifi:"
FILESEXTRAPATHS:prepend := "${THISDIR}/files/qcawifi/etc/ath/service_scripts/:"

S = "${WORKDIR}/wifi-scripts"

SRC_URI = "file://qcawifi \
	   file://read_caldata_to_fs.sh \
	   file://create_cfg_caldata.sh"

FILES:${PN} += "/lib/*"

do_install() {
        install -d ${D}/lib
        install -m 0755 ${WORKDIR}/read_caldata_to_fs.sh ${D}/lib/
        install -m 0755 ${WORKDIR}/create_cfg_caldata.sh ${D}/lib/

#	install -m 0755 ${WORKDIR}/qcawifi/etc/ath/service_scripts/update_smp_affinity.sh ${D}/etc/ath/service_scripts/update_smp_affinity.sh
}
