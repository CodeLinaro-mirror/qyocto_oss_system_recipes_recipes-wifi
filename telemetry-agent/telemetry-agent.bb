DESCRIPTION = "Kernel module for Qualcomm Wi-Fi telemetry agent"
LICENSE = "ISC"
LIC_FILES_CHKSUM = "file://${COREBASE}/meta/files/common-licenses/${LICENSE};md5=f3b90e78ea0cffb20bf5cca7947a896d"

inherit module

DEPENDS += "virtual/kernel open-mac80211"

S = "${WORKDIR}/telemetry_agent"

MODULE_EXTRA_SYMBOLS = "${STAGING_INCDIR}/mac80211/Module.symvers"

EXTRA_CFLAGS += " \
	-I${STAGING_INCDIR}/mac80211/ath \
	-Wall \
	-Werror \
	-Wno-unused-variable \
"

do_configure() {
	rm -rf ${S}
	cp -a ${TOPDIR}/../src/ipq/qca-wifi/telemetry_agent ${S}
}

do_compile() {
	unset LDFLAGS
	test -f ${MODULE_EXTRA_SYMBOLS}
	oe_runmake -C "${S}" \
		CROSS_COMPILE="${TARGET_PREFIX}" \
		ARCH="${KARCH}" \
		EXTRA_CFLAGS="${EXTRA_CFLAGS}" \
		KBUILD_EXTRA_SYMBOLS="${MODULE_EXTRA_SYMBOLS}" \
		KERNEL_PATH="${STAGING_KERNEL_BUILDDIR}" \
		BUILD_PROFILE="Open" \
		PWD="${S}" \
		all
}

do_install() {
	install -d ${D}${base_libdir}/modules/${KERNEL_VERSION}/kernel/drivers/${PN}
	install -m 0644 ${S}/telemetry_agent${KERNEL_OBJECT_SUFFIX} ${D}${base_libdir}/modules/${KERNEL_VERSION}/kernel/drivers/${PN}/
	install -d ${D}${includedir}
	install -m 0644 ${S}/inc/telemetry_agent_app_if.h ${D}${includedir}/
}
