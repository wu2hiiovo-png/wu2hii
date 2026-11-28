# Native VPN engine

The development/release workflow downloads the official libXray Android AAR at the pinned version `v26.11.9`, verifies its SHA-256 checksum, and places it here before Gradle compilation.

The AAR is not committed to this repository. Its upstream source and license are available at https://github.com/XTLS/libXray. Do not replace the pinned artifact without updating the checksum and reviewing the upstream release.

Never place node credentials or subscription links in this directory or in build artifacts.
