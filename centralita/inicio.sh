#!/bin/bash
[ ${#MNC} == 3 ] && D="ims.mnc${MNC}.mcc${MCC}.3gppnetwork.org" || D="ims.mnc0${MNC}.mcc${MCC}.3gppnetwork.org"
cp /etc/centralita/* /etc/asterisk/
cd /etc/asterisk
sed -i "s|IMS_DOMAIN|$D|g" pjsip.conf extensions.conf
sed -i "s|CLAVE_PC|$CLAVE_PC|g; s|IP_LAN|$IP_LAN|g; s|XARXA_LAN|$LAN|g; s|XARXA_CORE|$XARXA|g
        s|ICSCF_IP|$ICSCF_IP|g; s|SCSCF_IP|$SCSCF_IP|g; s|PCSCF_IP|$PCSCF_IP|g" pjsip.conf
chmod 600 pjsip.conf
# La veu va directa entre la centralita i els mòbils: cal passar pel UPF
ip route replace "$UE_IPV4_IMS" via "$UPF_IP" || echo "ERROR: sense ruta cap als mòbils, no se sentirà la veu"
mkdir -p /avisos /var/spool/asterisk/outgoing /var/run/asterisk
rm -f /var/spool/asterisk/outgoing/* /var/run/asterisk/*
exec asterisk -f
