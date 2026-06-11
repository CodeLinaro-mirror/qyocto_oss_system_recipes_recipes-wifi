DESCRIPTION = "Kernel driver for QCA Net Standby driver as of QSDK Makefile"
LICENSE = "ISC"
LIC_FILES_CHKSUM = "file://${EXTERNALSRC}/netstandby_main.c;beginline=1;endline=15;md5=79af514d1fcb9ed18bf84e9db9161e99"

inherit module externalsrc

CLEANBROKEN = "1"

SOC = "${@d.getVar('SOC_FAMILY', d, 1).split(':')[1]}"
SOC_TYPE = "${@d.getVar('SOC', d, 0).split('_')[0]}"

EXTERNALSRC = "${TOPDIR}/../qca/src/qca-rsrcmgr/driver/qca-net-standby"
EXTERNALSRC_BUILD = "${EXTERNALSRC}"
S = "${EXTERNALSRC}"

PACKAGE_NAME = "qca-net-standby"
PACKAGES += "kernel-module-${PACKAGE_NAME}"

DEPENDS += " \
    virtual/kernel \
    qca-nss-ppe \
    qca-nss-ppe-rule \
    qca-nss-dp \
    qca-ssdk-nohnat \
"

RDEPENDS:${PN} += " \
    qca-nss-ppe \
    qca-nss-dp \
    qca-ssdk-nohnat \
"

EXTRA_OEMAKE += " \
    KBUILD_EXTRA_SYMBOLS='${MODULE_EXTRA_SYMBOLS}' \
"

EXTRA_CFLAGS += " \
    -I${STAGING_INCDIR}/qca-nss-ppe \
    -I${STAGING_INCDIR}/qca-ssdk \
    -I${STAGING_INCDIR}/qca-ssdk/fal \
    -I${STAGING_INCDIR}/qca-ssdk/init \
    -I${STAGING_INCDIR}/qca-nss-dp \
    -I${STAGING_KERNEL_DIR}/user_headers/include \
"

EXTRA_CFLAGS:append:ipq53xx = " -DMHT_ETH_INTF -DTARGET_IPQ53xx"
EXTRA_CFLAGS:append:ipq54xx = " -DMHT_ETH_INTF -DTARGET_IPQ54xx"
EXTRA_CFLAGS:append:ipq52xx = " -DMHT_ETH_INTF -DTARGET_IPQ52xx"
EXTRA_CFLAGS:append:ipq96xx = " -DMHT_ETH_INTF -DTARGET_IPQ96xx"

MAKE_OPTS = "erp_phase_2=y"

PPE_STG_INCDIR = "${STAGING_INCDIR}/qca-nss-ppe"
DP_STG_INCDIR = "${STAGING_INCDIR}/qca-nss-dp"
SSDK_STG_INCDIR = "${STAGING_INCDIR}/qca-ssdk"
NAT46_STG_INCDIR = "${STAGING_INCDIR}/nat46"
RULE_STG_INCDIR = "${STAGING_INCDIR}/qca-nss-ppe-rule"

MODULE_EXTRA_SYMBOLS = " \
    ${PPE_STG_INCDIR}/Module.symvers \
    ${RULE_STG_INCDIR}/Module.symvers \
    ${DP_STG_INCDIR}/Module.symvers \
    ${SSDK_STG_INCDIR}/Module.symvers \
    ${NAT46_STG_INCDIR}/Module.symvers \
"

do_configure() {
    :
}

do_compile() {
    oe_runmake -C "${STAGING_KERNEL_BUILDDIR}" ${MAKE_OPTS} \
        CROSS_COMPILE="${TARGET_PREFIX}" \
        ARCH="${KARCH}" \
        M="${S}" \
        EXTRA_CFLAGS="${EXTRA_CFLAGS}" \
        modules
}

do_install() {
    install -d ${D}${base_libdir}/modules/${KERNEL_VERSION}/kernel/drivers/${PACKAGE_NAME}
    install -m 0644 ${S}/qca-net-standby${KERNEL_OBJECT_SUFFIX} \
        ${D}${base_libdir}/modules/${KERNEL_VERSION}/kernel/drivers/${PACKAGE_NAME}/

    install -d ${D}${includedir}/rsrcmgr-netstandby-drv
    install -m 0644 ${S}/include/* ${D}${includedir}/rsrcmgr-netstandby-drv/
    install -m 0644 ${S}/Module.symvers ${D}${includedir}/rsrcmgr-netstandby-drv/Module.symvers
}

FILES:${PN} += " \
    ${includedir}/rsrcmgr-netstandby-drv \
"
