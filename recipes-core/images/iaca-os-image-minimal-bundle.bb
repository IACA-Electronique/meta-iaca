SUMMARY = "RAUC update bundle for iaca-os-image-minimal"
# CLOSED: the recipe only fetches signing keys and a hook script (no licensed
# sources), which would otherwise trip the license-checksum QA check.
LICENSE = "CLOSED"

FILESEXTRAPATHS:prepend := "${THISDIR}/files:${THISDIR}/../rauc/files:"

inherit bundle

RAUC_BUNDLE_COMPATIBLE = "iaca-os-raspberrypi5"
RAUC_BUNDLE_VERSION ?= "${DISTRO_VERSION}"
RAUC_BUNDLE_SLOTS = "boot rootfs"

RAUC_SLOT_boot = "iaca-os-image-minimal"
RAUC_SLOT_boot[file] = "iaca-os-image-minimal-${MACHINE}.rootfs.dir/boot.tar.gz"
RAUC_SLOT_boot[rename] = "boot.tar.gz"

RAUC_SLOT_rootfs = "iaca-os-image-minimal"
RAUC_SLOT_rootfs[fstype] = "ext4"
RAUC_SLOT_rootfs[rename] = "rootfs.ext4"

# Development signing key (NEVER use these in production)
RAUC_KEY_FILE ?= "${S}/development-1.key.pem"
RAUC_CERT_FILE ?= "${S}/development-1.cert.pem"

# Use the verity bundle format (silences the 'plain' default warning)
RAUC_BUNDLE_FORMAT = "verity"

# HOOKS
# 'post-install' on the rootfs slot ([image.*] hooks=) makes RAUC call
# 'slot-post-install' on the device after the image has been written to the
# inactive slot. RAUC validates the manifest at bundle creation time and
# refuses to build ("Hooks used, but no hook 'filename' defined in [hooks]
# section") when an image uses hooks but the bundle manifest has no [hooks]
# filename, so the hook script is still shipped in the bundle.
# The executable that actually runs on the device, however, is the one
# installed by rauc-conf and registered in the device's system.conf via
# [hooks] filename=/usr/lib/rauc/hook-post-install.sh.
RAUC_BUNDLE_HOOKS[file] = "hook-post-install.sh"

RAUC_SLOT_rootfs[hooks] = "post-install"

SRC_URI += "file://development-1.key.pem file://development-1.cert.pem file://hook-post-install.sh"

COMPATIBLE_MACHINE = "raspberrypi5|raspberrypi4"