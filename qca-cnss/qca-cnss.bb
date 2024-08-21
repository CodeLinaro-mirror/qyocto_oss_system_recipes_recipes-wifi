DESCRIPTION = "IPQ CNSS Wifi Platform Driver"

FILESPATH =+ "${TOPDIR}/../opensource/:"
FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

LICENSE = "GPLv2"
LIC_FILES_CHKSUM = "file://main.c;\
beginline=3;endline=10;md5=63e308f9ca42bb024c8a99aee029358b"

inherit autotools-brokensep module

CLEANBROKEN = "1"

do_unpack[deptask] = "do_populate_sysroot"
DEPENDS = "virtual/kernel"
SRC_URI = "file://qca-cnss"

S = "${WORKDIR}/qca-cnss"

FILES:${PN} += "/usr/lib/modules/${KERNEL_VERSION}/"

EXTRA_OEMAKE += "TARGET_SUPPORT=${BASEMACHINE}"

EXTRA_OECONF += "--with-kernel-src=${STAGING_KERNEL_DIR} \
                 --with-kernel=${STAGING_KERNEL_BUILDDIR} \
                 --with-sanitized-headers=${STAGING_KERNEL_BUILDDIR}/usr/include"

#export CONFIG_BUILD_YOCTO="y"
export QCA_CNSS_PCI_SUPPORT="y"
export QCA_CNSS_DEBUG_SUPPORT="y"

do_compile:prepend() {
	if [ "${KERNEL_VERSION}" > "6.6" ]; then
	export QCA_CNSS_LINUX_6_x_SUPPORT="y"
	fi
}

do_install:append() {
	install -m 0755 -d ${D}/usr/include
	install -m 0755 -d ${STAGING_DIR}/usr/include

	cp ${S}/include/cnss2.h ${D}/usr/include/
	cp -af ${TOPDIR}/../opensource/qca-cnss/include/cnss2.h ${STAGING_DIR}/usr/include

	install -d ${D}${nonarch_base_libdir}/modules/${KERNEL_VERSION}/
	install -m 0755 ${S}/ipq_cnss2.ko ${D}/${nonarch_base_libdir}/modules/${KERNEL_VERSION}/
	rm -rf "${D}${base_libdir}/modules/${KERNEL_VERSION}/extra"
}
