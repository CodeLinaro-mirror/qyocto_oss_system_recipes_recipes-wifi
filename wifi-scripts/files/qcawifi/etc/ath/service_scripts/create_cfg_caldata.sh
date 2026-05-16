#!/bin/sh
#
# Copyright (c) 2015, 2020, The Linux Foundation. All rights reserved.
# Copyright (c) 2024 Qualcomm Innovation Center, Inc. All rights reserved.

# Permission to use, copy, modify, and/or distribute this software for any
# purpose with or without fee is hereby granted, provided that the above
# copyright notice and this permission notice appear in all copies.

# THE SOFTWARE IS PROVIDED "AS IS" AND THE AUTHOR DISCLAIMS ALL WARRANTIES
# WITH REGARD TO THIS SOFTWARE INCLUDING ALL IMPLIED WARRANTIES OF
# MERCHANTABILITY AND FITNESS. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR
# ANY SPECIAL, DIRECT, INDIRECT, OR CONSEQUENTIAL DAMAGES OR ANY DAMAGES
# WHATSOEVER RESULTING FROM LOSS OF USE, DATA OR PROFITS, WHETHER IN AN
# ACTION OF CONTRACT, NEGLIGENCE OR OTHER TORTIOUS ACTION, ARISING OUT OF
# OR IN CONNECTION WITH THE USE OR PERFORMANCE OF THIS SOFTWARE.

# Runtime note:
# On some RDKB images ipq_board_name is provided by /lib/ipq.sh. Source it when
# present, but keep a fallback path because some targets expose only
# /tmp/sysinfo/board_name.
[ -e /lib/ipq.sh ] && . /lib/ipq.sh

get_rdkb_board_name()
{
	if command -v ipq_board_name >/dev/null 2>&1; then
		ipq_board_name
	elif [ -f /tmp/sysinfo/board_name ]; then
		cat /tmp/sysinfo/board_name
	fi
}

get_config_file_path()
{
	local file_type brd_name board
	local ini_path
	local caldata_path

	if [[ $# -ne 1 ]]; then
		return
	fi

	file_type="$1"

	case "$file_type" in
	ini|caldata) ;;
	*) return ;;
	esac

	[ -f /tmp/sysinfo/board_name ] && {
		brd_name=$(echo $(get_rdkb_board_name) | awk -F '-' '{print $2}')
		board=$brd_name$(echo $(get_rdkb_board_name) | awk -F "$brd_name" '{print$2}')
	}

	case "$board" in
	ap-sdxlemur* | ap-sdxpinn*)
		ini_path="/etc/misc/ipq/ini"
		caldata_path="/data/vendor/wifi/caldata"
	;;
	*)
		ini_path="/ini"
		caldata_path="/lib/firmware"
	;;
	esac

	case "$file_type" in
	ini)
		echo "$ini_path"
	;;
	caldata)
		echo "$caldata_path"
	;;
	esac
}

# Return 0 (true) if KEY is enabled in CONF, else return 1 (false).
# Accepts: 1, true, yes, on  (case-insensitive)
conf_bool_enabled()
{
	conf_file="$1"
	conf_key="$2"

	[ -f "$conf_file" ] || return 1

	awk -v key="$conf_key" '
		BEGIN { found = 0 }

		/^[[:space:]]*$/ || /^[[:space:]]*#/ { next }

		{
			line = $0
			gsub(/\r/, "", line)

			pos = index(line, "=")
			if (pos == 0)
				next

			k = substr(line, 1, pos-1)
			v = substr(line, pos+1)

			gsub(/^[[:space:]]+|[[:space:]]+$/, "", k)
			gsub(/^[[:space:]]+|[[:space:]]+$/, "", v)

			k = tolower(k)
			v = tolower(v)
			key = tolower(key)

			if (k == key) {
				if (v == "1" || v == "true" || v == "yes" || v == "on")
					found = 1
				exit
			}
		}

	END {
		if (found)
			exit 0
		else
			exit 1
	}
	' "$conf_file"
}

# Return the raw value string for KEY from CONF.
# Prints the value to stdout and returns non-zero if KEY is not present.
conf_get_value()
{
	local conf_file="$1"
	local conf_key="$2"

	[ -f "$conf_file" ] || return 1

	awk -v key="$conf_key" '
		BEGIN { found = 0 }

		/^[[:space:]]*$/ || /^[[:space:]]*#/ { next }

		{
			line = $0
			gsub(/\r/, "", line)

			pos = index(line, "=")
			if (pos == 0)
				next

			k = substr(line, 1, pos-1)
			v = substr(line, pos+1)

			gsub(/^[[:space:]]+|[[:space:]]+$/, "", k)
			gsub(/^[[:space:]]+|[[:space:]]+$/, "", v)

			if (tolower(k) == tolower(key)) {
				print v
				found = 1
				exit
			}
		}

	END {
		if (!found)
			exit 1
	}
	' "$conf_file"
}

create_cfg_caldata() {
	local brd_name=$(echo $(get_rdkb_board_name) | awk -F '-' '{print $2}')
	local brd=$brd_name$(echo $(get_rdkb_board_name) | awk -F "$brd_name" '{print$2}')
	local fw_caldata=$(get_config_file_path "caldata")

	awk -F ',' -v apdk='/tmp/' -v mtdblock=$1 -v ahb_dir=$2 -v pci_dir=$3 -v pci1_dir=$4 -v board=$brd -v fw_path=$fw_caldata '{
		if ($1 == board) {
			print $1 "\t" $2 "\t" $3 "\t" $4 "\t" $5 "\t" $6
                        file_suffix=$6+1
			BDF_SIZE=0
			if ($6 == 255) {
				print "Internal radio"
				cmd ="stat -Lc%s " fw_path "/" ahb_dir "/bdwlan.b" $2 " 2> /dev/null"
				cmd | getline BDF_SIZE
				close(cmd)
				if(!BDF_SIZE) {
					print "BDF file for Board id " $2 " not found. Using default value"
					BDF_SIZE=131072
				}
				cmd = "dd if="mtdblock" of=" apdk ahb_dir "/caldata.bin bs=1 count=" BDF_SIZE " skip=" $4
				system(cmd)
				cmd = "cp " apdk ahb_dir "/caldata.bin " fw_path "/" ahb_dir "/"
				system(cmd)
			} else {
				print "PCI radio"
				dir_lib=pci_dir
				if ($3 == 2){
					print "Inside slot instance 2"
					if (pci1_dir != 0) {
						dir_lib=pci1_dir
					}
				}
				cmd ="stat -Lc%s " fw_path "/" dir_lib "/bdwlan.b" $2 " 2> /dev/null"
				cmd | getline BDF_SIZE
				close(cmd)
				if(!BDF_SIZE) {
					print "BDF file for Board id " $2 " not found. Using default value"
					if (dir_lib == "qcn9224")
						BDF_SIZE=184320
					#Adding additional condition check for pebble wideband case
					else if (dir_lib == "qcn6432" && $2 == 0070)
						BDF_SIZE=168960
					else
						BDF_SIZE=131072
				}
				cmd = "dd if="mtdblock" of=" apdk dir_lib "/caldata_" file_suffix ".b" $2 " bs=1 count=" BDF_SIZE " skip=" $4
				system(cmd)
				cmd = "cp " apdk dir_lib "/caldata_" file_suffix ".b" $2 " " fw_path "/" dir_lib "/"
				system(cmd)
			}
		}
	}' $fw_caldata/ftm.conf

	case "$brd" in
	ap-sdxpinn*)
		;;
	*)
		[ -f $fw_caldata/$2/caldata.bin ] || touch $fw_caldata/$2/caldata.bin
		;;
	esac

}

do_ftm_conf_override()
{
        #Necessary conditon check, This method will be invoked only for below mentioned RDP's
        #Inside this API, we will update the ftm.conf file with DTS board ID values maintained.
        #This is applicable only for below mentioned RDP's, For other RDP's return [Do nothing]
        local brd_name=$(echo $(get_rdkb_board_name) | awk -F '-' '{print $2}')
        local board=$brd_name$(echo $(get_rdkb_board_name) | awk -F "$brd_name" '{print$2}')
        local ftm_conf_path=$(get_config_file_path "caldata")
        local board_id_2g
        local board_id_5g
        local board_id_6g

        case "$board" in
                ap-mi04.3*|ap-mi04.1*|ap-mi01.3*)
                board_id_2g=`hexdump -C /proc/device-tree/soc/wifi@c0000000/qcom,board_id | awk '{print $5}'`
                board_id_5g=`hexdump -C /proc/device-tree/soc/wifi4@f00000/qcom,board_id | awk '{print $5}'`
                board_id_6g=`hexdump -C /proc/device-tree/soc/wifi5@f00000/qcom,board_id | awk '{print $5}'`
                        ;;
                ap-mi01.14)
                board_id_2g=`hexdump -C /proc/device-tree/soc/wifi@c0000000/qcom,board_id | awk '{print $5}'`
                board_id_5g=`hexdump -C /proc/device-tree/soc/wifi1@f00000/qcom,board_id | awk '{print $5}'`
                board_id_6g=`hexdump -C /proc/device-tree/soc/wifi2@f00000/board_id | awk '{print $5}'`
                        ;;
                *)
                        echo "Board name is $board -do_ftm_conf_override API not applicable" > /dev/console && return
                ;;
        esac

        awk -F',' -v board=$board -v board_id_2g=$board_id_2g -v board_id_5g=$board_id_5g -v board_id_6g=$board_id_6g '{
                if ($1 == board) {
                        print $1 "\t" $2 "\t" $3 "\t" $4 "\t" $5 "\t" $6 "\t" NR
                        lineNumber=NR
                        if ($3 == 0){
                                print "2G slot Instance -lineNumber" lineNumber "DTS board ID - "board_id_2g
                                cmd = "sed -i " lineNumber"s" "\/" $2 "\/" board_id_2g "\/" " $ftm_conf_path/ftm.conf"
                        }
                        if ($3 == 1){
                                print "5G slot Instance -lineNumber" lineNumber "DTS board ID - "board_id_5g
                                cmd = "sed -i " lineNumber"s" "\/" $2 "\/" "00" board_id_5g "\/" " $ftm_conf_path/ftm.conf"
                        }
                        else if($3 == 2)
                        {
                                print "6G slot Instance -lineNumber" lineNumber "DTS board ID - "board_id_6g
                                cmd = "sed -i " lineNumber"s" "\/" $2 "\/" "00" board_id_6g "\/" " $ftm_conf_path/ftm.conf"
                        }
                        system(cmd)
                }
        }' $ftm_conf_path/ftm.conf
}

#create_cfg_caldata_mr is the new api added for multi radio support
# For 11bn attach RDPs, uncompression is handled if art_compression.conf is available
#To call this API, ftm.conf entry should have DIR argument with the existing arguments 
#while calling it should have 2 aruguments mtdblock and integrated radio
#Ex : create_cfg_caldata_mr "${mtdblock}" "Integrated radio"

create_cfg_caldata_mr()
{
    local brd_name=$(echo $(get_rdkb_board_name) | awk -F '-' '{print $2}')
    local brd=$brd_name$(echo $(get_rdkb_board_name) | awk -F "$brd_name" '{print$2}')
    local ftm_conf_path=$(get_config_file_path "caldata")
    local grep_val=$(grep $brd $ftm_conf_path/ftm.conf)
    local num_rows="$(grep -w -c $brd $ftm_conf_path/ftm.conf)"
    local apdk="/tmp"

    local ART_COMPRESSION_ENABLED=0
    local ART_SLOT_OFFSET_KB=0
    local ART_PARTITION_SIZE_KB=512
    local READ_IF=$1
    local WLAN_CALDATA_PARTITION_SIZE=0


    if conf_bool_enabled /tmp/art.conf ART_COMPRESSION; then
       ART_COMPRESSION_ENABLED=1
       ART_SLOT_OFFSET_KB=$(conf_get_value /tmp/art.conf ART_SLOT_OFFSET_KB)
       [ -n "$ART_SLOT_OFFSET_KB" ] || ART_SLOT_OFFSET_KB=0
       ART_PARTITION_SIZE_KB=$(conf_get_value /tmp/art.conf ART_PARTITION_SIZE_KB)
       [ -n "$ART_PARTITION_SIZE_KB" ] || ART_PARTITION_SIZE_KB=512

       if [ "$ART_SLOT_OFFSET_KB" -gt 0 ]; then
           WLAN_CALDATA_PARTITION_SIZE=$((ART_PARTITION_SIZE_KB - ART_SLOT_OFFSET_KB))
           # Design note:
           # ART on 11bn RDPs is a mixed-format image. The first ART_SLOT_OFFSET_KB KB hold
           # Ethernet MAC address region and must remain raw so the
           # booted system can read them directly from flash without LZMA decompression.
           # Only the WLAN calibration area after that offset is stored in compressed form.
           #
           # We therefore split the image into:
           #   1. virtual_art_ethphy.bin              -> raw prefix from flash
           #   2. virtual_art_wlan_caldata.bin.lzma  -> compressed WLAN calibration suffix
           #
           # After decompressing the WLAN part, we manually concatenate both sections back
           # into virtual_art.bin so every downstream caldata consumer still sees a single
           # logical ART replica in /tmp while preserving the raw-on-flash layout contract.
           dd if=$READ_IF of=${apdk}/virtual_art_ethphy.bin bs=1024 count=$ART_SLOT_OFFSET_KB
           dd if=$READ_IF of=${apdk}/virtual_art_wlan_caldata.bin.lzma bs=1024 skip=$ART_SLOT_OFFSET_KB
           lzma -fdv --single-stream ${apdk}/virtual_art_wlan_caldata.bin.lzma || {
               dd if=/dev/zero of=${apdk}/virtual_art_wlan_caldata.bin bs=1024 count=$WLAN_CALDATA_PARTITION_SIZE
           }
           cat ${apdk}/virtual_art_ethphy.bin ${apdk}/virtual_art_wlan_caldata.bin > ${apdk}/virtual_art.bin
       else
           #FTM Daemon compresses the caldata and writes the lzma file in ART Partition
           dd if=$READ_IF of=${apdk}/virtual_art.bin.lzma
           lzma -fdv --single-stream ${apdk}/virtual_art.bin.lzma || {
               dd if=/dev/zero of=${apdk}/virtual_art.bin bs=1024 count=$ART_PARTITION_SIZE_KB
           }
       fi
       READ_IF=${apdk}/virtual_art.bin
    fi

    # Loop to process the output
    for i in `seq 1 $num_rows`
    do

        #Parse the FTM.conf file and Get the Values
        ROW_VAL=$(echo $grep_val | awk -v i=$i '{print $i}')
        BOARD_ID=$(echo $ROW_VAL | awk -F ',' '{print $2}')
        SLOT_ID=$(echo $ROW_VAL | awk -F ',' '{print $3}')
        OFFSET=$(echo $ROW_VAL | awk -F ',' '{print $4}')
        SIZE=$(echo $ROW_VAL | awk -F ',' '{print $5}')
        IS_PCI=$(echo $ROW_VAL | awk -F ',' '{print $6}')
        DIR_LIB=$(echo $ROW_VAL | awk -F ',' '{print $7}')

        echo -e $brd "\t" $BOARD_ID "\t"  $SLOT_ID "\t" $OFFSET "\t" $SIZE "\t" $IS_PCI "\t" $DIR_LIB

        #Get the BDF size
        BDF_FILE="/lib/firmware/${DIR_LIB}/bdwlan.b${BOARD_ID}"

        if [ -f "$BDF_FILE" ]; then
            BDF_SIZE=$(stat -Lc%s "$BDF_FILE")
        else
            BDF_SIZE=$SIZE
        fi

        echo "BDF_SIZE -" $BDF_SIZE

        if [ $IS_PCI == "255" ]
        then
            cmd=$(dd if=$READ_IF of="$apdk"/"$DIR_LIB"/caldata.bin bs=1 count="$BDF_SIZE" skip="$OFFSET")
            cp -f "$apdk"/"$DIR_LIB"/caldata.bin /lib/firmware/"$DIR_LIB"/
        else
            if [ "$DIR_LIB" == "qcn9160" ]
            then
                cmd=$(dd if=$READ_IF of="$apdk"/"$DIR_LIB"/caldata_"$SLOT_ID".bin bs=1 count="$BDF_SIZE" skip="$OFFSET")
                cp -f "$apdk"/"$DIR_LIB"/caldata_"$SLOT_ID".bin /lib/firmware/"$DIR_LIB"/
            else
                cmd=$(dd if=$READ_IF of="$apdk"/"$DIR_LIB"/caldata_"$SLOT_ID".b"$BOARD_ID" bs=1 count="$BDF_SIZE" skip="$OFFSET")
                cp -f "$apdk"/"$DIR_LIB"/caldata_"$SLOT_ID".b"$BOARD_ID" /lib/firmware/"$DIR_LIB"/
            fi
        fi

        [ -f $ftm_conf_path/$2/caldata.bin ] || touch $ftm_conf_path/$2/caldata.bin
    done
}
