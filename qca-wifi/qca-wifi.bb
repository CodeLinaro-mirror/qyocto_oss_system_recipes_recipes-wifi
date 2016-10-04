DESCRIPTION = "wlan Driver"
LICENSE = "GPLv2"
LIC_FILES_CHKSUM = "file://Notice.txt;md5=fdc9f0dbe9963b79f2022c7e8589df81"

inherit module

FILESPATH =+ "${TOPDIR}/../wifi/:"
FILESEXTRAPATHS_prepend := "${THISDIR}/files:"

SRC_URI = "file://qca-wifi-10.4 \
	   file://0001-qca-wifi-10.4-Add-support-to-build-with-yocto.patch \
	   "
DEPENDS = "virtual/kernel qca-nss-drv iproute2"

S = "${WORKDIR}/qca-wifi-10.4"

PACKAGES += "kernel-module-wifi ${PN}-tools ${PN}-so"
#FILES_${PN}-so = "${libdir}/*"
FILES_${PN}-dev = "/usr/include/*"
FILES_${PN}-tools = " \
		${sbindir}/athdiag \
		${sbindir}/80211stats \
		${sbindir}/wlanconfig \
		${sbindir}/pktlogdump \
		${sbindir}/wifitool \
		${sbindir}/athstats \
		${sbindir}/athstatsclr \
		${sbindir}/pktlogconf \
		${sbindir}/exttool \
		${sbindir}/assocdenialnotify \
		${sbindir}/thermaltool \
		${sbindir}/apstats \
		${sbindir}/wps_enhc \
		"

INSANE_SKIP_${PN} += "dev-so-tools"
#INSANE_SKIP_${PN} += "installed-vs-stripped"

BUILD_VARIANT = "unified.profile"

setup_build_variables() {
	export FW_INCLUDE_PATH="${STAGING_DIR_TARGET}/qca-wifi/include"; \
	export HALPHY_TOOLS_PATH="${STAGING_DIR_TARGET}/qca-wifi/wlan/halphy_tools"; \
	export MAKE="make"; \
	export LINUX_VERSION="${KERNEL_VERSION}"; \
	export LINUX_DIR="${STAGING_KERNEL_BUILDDIR}"; \
	export LINUX_SRC_DIR="${STAGING_KERNEL_BUILDDIR}/source"; \
	export ARCH="arm"; \
	export DRIVER_PATH="${S}"; \
	export BUILD_VARIANT="unified.profile"; \
	export TARGET_CROSS="${TARGET_PREFIX}"; \
	export QCA_PLATFORM="ipq806x"; \
	export BIG_ENDIAN_HOST="0"; \
	export TARGET_CFLAGS="${TOOLCHAIN_OPTIONS} -I${STAGING_INCDIR}"; \
	export TARGET_LDFLAGS="-L${STAGING_LIBDIR} -lm -lc"; \
	export PKG_BUILD_DIR="${S}"; \
	export STAGING_DIR="${STAGING_DIR_TARGET}"; \
	export QCAWLAN_MAKEOPTS="$(cat ${S}/os/linux/configs/config.wlan.${BUILD_VARIANT})";
}

do_compile() {
		setup_build_variables
		make -C ${S} src_prepare all_build
}

do_install() {
	install -d ${D}${sbindir}
	install -d ${D}${libdir}
	install -d ${D}${includedir}
	install -d ${D}${base_libdir}/modules/${KERNEL_VERSION}/kernel/drivers/${PN}
	export INSTALL_BIN="install -m 755"
	export INSTALL_DATA="install -m 644"
	export INSTALL_ROOT_DRV="${D}${base_libdir}/modules/${KERNEL_VERSION}/kernel/drivers/${PN}"
	export PKG_BUILD_DIR="${S}"
	oe_runmake INSTALL_BIN_DEST="${D}${sbindir}" INSTALL_LIB_DEST="${D}${libdir}" tools_installonly driver_installonly
	oe_runmake INSTALL_DEST="${D}${includedir}" install_headers
	rm -rf ${D}${libdir}
}
