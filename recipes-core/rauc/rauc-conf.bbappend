FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

# Production CA cert: set IACA_RAUC_CA_DIR to a directory containing ca.cert.pem
# to override the development CA shipped in this layer (same filename, so
# system.conf keeps pointing at /usr/lib/rauc/ca.cert.pem).
python () {
    import os
    ca_dir = os.environ.get('IACA_RAUC_CA_DIR')
    if ca_dir:
        d.prependVar('FILESEXTRAPATHS', ca_dir + ':')
}

SRC_URI += "file://system.conf \
            file://ca.cert.pem \
            file://rauc-bootselect.sh \
            file://hook-post-install.sh"

# Keyring that the DEVICE uses to verify bundles (public CA cert only!)
RAUC_KEYRING_FILE = "ca.cert.pem"

RAUC_CONFIG_DIR = "${nonarch_libdir}/rauc"

# Install the custom bootloader backend script
do_install:append() {
    install -d ${D}${RAUC_CONFIG_DIR}

    install -m 0755 ${UNPACKDIR}/system.conf ${D}${RAUC_CONFIG_DIR}/system.conf
    install -m 0755 ${UNPACKDIR}/rauc-bootselect.sh ${D}${RAUC_CONFIG_DIR}/rauc-bootselect
    install -m 0755 ${UNPACKDIR}/hook-post-install.sh ${D}${RAUC_CONFIG_DIR}/hook-post-install.sh
}