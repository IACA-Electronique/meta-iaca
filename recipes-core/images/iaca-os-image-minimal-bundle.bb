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

# Signing key/cert. For production builds, point the environment at the real
# key material (absolute paths, kept outside the repo):
#   IACA_RAUC_SIGN_KEY=/secure/keys/prod.key.pem \
#   IACA_RAUC_SIGN_CERT=/secure/keys/prod.cert.pem \
#   IACA_RAUC_PRODUCTION=1 bitbake iaca-os-image-minimal-bundle
# Defaults to the development key (NEVER use these in production).
RAUC_KEY_FILE ?= "${@os.environ.get('IACA_RAUC_SIGN_KEY', '${S}/development-1.key.pem')}"
RAUC_CERT_FILE ?= "${@os.environ.get('IACA_RAUC_SIGN_CERT', '${S}/development-1.cert.pem')}"

# Fail a production build if the development signing key is still in use.
python __anonymous () {
    import os
    if os.environ.get('IACA_RAUC_PRODUCTION'):
        if 'development-1' in (d.getVar('RAUC_KEY_FILE') or ''):
            bb.fatal('IACA_RAUC_PRODUCTION is set but the development signing key is still in use')
}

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