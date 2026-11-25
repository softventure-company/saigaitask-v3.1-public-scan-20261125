#!/bin/sh

SCRIPT_DIR=$(cd $(dirname ${BASH_SOURCE:-$0}); pwd)
cd $SCRIPT_DIR

SAIGAITASK_URL=${SAIGAITASK_URL:-http://localhost:8080/SaigaiTask}
SAIGAITASK_ADMIN_PASSWORD=${SAIGAITASK_ADMIN_PASSWORD:-"admin"}
SAIGAITASK_INITSETUP_PARAM_SYSTEMNAME=${SAIGAITASK_INITSETUP_PARAM_SYSTEMNAME:-Open-Xedge}
SAIGAITASK_INITSETUP_PARAM_DOMAIN=${SAIGAITASK_INITSETUP_PARAM_DOMAIN:-localhost}
SAIGAITASK_INITSETUP_PARAM_ALARMINTERVAL=${SAIGAITASK_INITSETUP_PARAM_ALARMINTERVAL:-120}
SAIGAITASK_INITSETUP_PARAM_LOCALGOVTYPEID=${SAIGAITASK_INITSETUP_PARAM_LOCALGOVTYPEID:-1}
SAIGAITASK_INITSETUP_PARAM_PREF=${SAIGAITASK_INITSETUP_PARAM_PREF:-}
SAIGAITASK_INITSETUP_PARAM_PREFCODE=${SAIGAITASK_INITSETUP_PARAM_PREFCODE:-}
SAIGAITASK_INITSETUP_PARAM_CITY=${SAIGAITASK_INITSETUP_PARAM_CITY:-}
SAIGAITASK_INITSETUP_PARAM_CITYCODE=${SAIGAITASK_INITSETUP_PARAM_CITYCODE:-}
SAIGAITASK_INITSETUP_PARAM_NOTE=${SAIGAITASK_INITSETUP_PARAM_NOTE:-}
SAIGAITASK_INITSETUP_PARAM_IMPORTMODE=${SAIGAITASK_INITSETUP_PARAM_IMPORTMODE:-1}
SAIGAITASK_INITSETUP_PARAM_PASSWORD=${SAIGAITASK_INITSETUP_PARAM_PASSWORD:-}
SAIGAITASK_INITSETUP_PARAM_ECOMUSER=${SAIGAITASK_INITSETUP_PARAM_ECOMUSER:-}
SAIGAITASK_INITSETUP_PARAM_TEMPLATEFILE=${SAIGAITASK_INITSETUP_PARAM_TEMPLATEFILE:-}
SAIGAITASK_INITSETUP_PARAM_RESTOREMODE=${SAIGAITASK_INITSETUP_PARAM_RESTOREMODE:-0}
SAIGAITASK_INITSETUP_PARAM_SITENAME=${SAIGAITASK_INITSETUP_PARAM_SITENAME:-}
SAIGAITASK_INITSETUP_PARAM_MAPRESTORECOMMUNITYID=${SAIGAITASK_INITSETUP_PARAM_MAPRESTORECOMMUNITYID:-0}
SAIGAITASK_INITSETUP_PARAM_MAPRESTOREGROUPID=${SAIGAITASK_INITSETUP_PARAM_MAPRESTOREGROUPID:-0}

cookie=cookie.txt
header=header.txt
output=output.txt

function onfailure() {
    echo "please check $(realpath $output)"
}
function getInputValue() {
    name=$1
    grep "<input.*name=\"$name\"" $output | sed -e 's/.*value="\(.*\)".*/\1/g'
}


#####################################
## check domain exists
#####################################

curl --dump-header $header -s -o $output\
     --header "Host: $SAIGAITASK_INITSETUP_PARAM_DOMAIN" \
     $SAIGAITASK_URL/login 
localgovinfoid=$(getInputValue localgovinfoid)

#echo $localgovinfoid
if [ $localgovinfoid -eq 0 ]; then
    echo "domain:$SAIGAITASK_INITSETUP_PARAM_DOMAIN not exists"
    echo "need setupper"
else
    echo "domain:$SAIGAITASK_INITSETUP_PARAM_DOMAIN already exists"
    echo "no need setupper"
    exit 0
fi

#####################################
## login
#####################################

# GET JSESSIONID, _csrf by admin login
curl -c $cookie --dump-header $header -s -o $output \
     $SAIGAITASK_URL/login?type=admin
_csrf=$(getInputValue "_csrf")

# POST login
data="session_token=null&currenttab=0&localgovinfoid=0&returnpath=&type=admin"
data="${data}&groupid=admin&password=${SAIGAITASK_ADMIN_PASSWORD}"
data="${data}&langCode=en&logintask=&_csrf=${_csrf}"
curl -b $cookie --dump-header $header -s -o $output \
     -d "$data" \
     $SAIGAITASK_URL/login
ret=$(grep "Location: /SaigaiTask/admin/mainFrame/" $header > /dev/null; echo $?)
if [ $ret -eq 0 ]; then
    echo "admin login success"
else
    echo "admin login failure";
    onfailure
    exit 10
fi


#####################################
## setupper
#####################################
# GET _csrf token, _synchronizerToken
curl -b $cookie --dump-header $header -s -o $output \
     $SAIGAITASK_URL/admin/setupper/?localgovinfoid=0

function postSetupper() {
    templatefile="_templateFile=" # dummy param
    if [ $SAIGAITASK_INITSETUP_PARAM_IMPORTMODE -ne 0 ]; then
	if [ -z "$SAIGAITASK_INITSETUP_PARAM_TEMPLATEFILE" ]; then
	    echo "SAIGAITASK_INITSETUP_PARAM_TEMPLATEFILE required"
	    echo "setupper failure"
	    exit 11
	fi
    fi
    if [ ! -z "$SAIGAITASK_INITSETUP_PARAM_TEMPLATEFILE" ]; then
	if [ ! -e $SAIGAITASK_INITSETUP_PARAM_TEMPLATEFILE ]; then
	    echo "SAIGAITASK_INITSETUP_PARAM_TEMPLATEFILE not exists"
	    echo "$SAIGAITASK_INITSETUP_PARAM_TEMPLATEFILE"
	    echo "setupper failure"
	    exit 12
	fi
	templatefile="templateFile=@$SAIGAITASK_INITSETUP_PARAM_TEMPLATEFILE"
    fi

    # ここでは -o $output が効かないため、リダイレクトで出力する
    curl -b $cookie --dump-header $header -s \
         \ # hidden params \
         -F "_csrf=$(getInputValue _csrf)" \
         -F "saigaitask._synchronizerToken=$(getInputValue saigaitask._synchronizerToken)" \
         -F "section=" \
         -F "valid=true" \
         -F "localgovinfoid=0" \
         -F "admin=true" \
         \ # System settings \
         -F "systemname=$SAIGAITASK_INITSETUP_PARAM_SYSTEMNAME" \
         -F "domain=$SAIGAITASK_INITSETUP_PARAM_DOMAIN" \
         -F "alarminterval=$SAIGAITASK_INITSETUP_PARAM_ALARMINTERVAL" \
         \ # Local gov. info \
         -F "localgovtypeid=$SAIGAITASK_INITSETUP_PARAM_LOCALGOVTYPEID" \
         -F "pref=$SAIGAITASK_INITSETUP_PARAM_PREF" \
         -F "prefcode=$SAIGAITASK_INITSETUP_PARAM_PREFCODE" \
         -F "city=$SAIGAITASK_INITSETUP_PARAM_CITY" \
         -F "citycode=$SAIGAITASK_INITSETUP_PARAM_CITYCODE" \
         -F "note=$SAIGAITASK_INITSETUP_PARAM_NOTE" \
         \ # Import settings \
         -F "importmode=$SAIGAITASK_INITSETUP_PARAM_IMPORTMODE" \
         -F "password=$SAIGAITASK_INITSETUP_PARAM_PASSWORD" \
         -F "ecomuser=$SAIGAITASK_INITSETUP_PARAM_ECOMUSER" \
         -F "templateFileMode=$SAIGAITASK_INITSETUP_PARAM_TEMPLATEFILEMODE" \
         -F "$templatefile" \
         -F "restoremode=$SAIGAITASK_INITSETUP_PARAM_RESTOREMODE" \
         -F "siteName=$SAIGAITASK_INITSETUP_PARAM_SITENAME" \
         -F "mapRestoreCommunityid=$SAIGAITASK_INITSETUP_PARAM_MAPRESTORECOMMUNITYID" \
         -F "mapRestoreGroupid=$SAIGAITASK_INITSETUP_PARAM_MAPRESTOREGROUPID" \
         "$SAIGAITASK_URL/admin/setupper/initSetup/insert?_csrf=$(getInputValue _csrf)" \
	 > $output
}

# POST execute setupper (uploaded file)
SAIGAITASK_INITSETUP_PARAM_TEMPLATEFILEMODE=0
postSetupper

# バージョン不一致の警告が出た場合は再送信する
grep "Register again to continue importing configuration" $output >/dev/null;
if [ $? -eq 0 ]; then
    # POST execute setupper (uploaded file)
    SAIGAITASK_INITSETUP_PARAM_TEMPLATEFILEMODE=1
    postSetupper
fi


# 0: インポートしない場合
if [ $SAIGAITASK_INITSETUP_PARAM_IMPORTMODE -eq 0 ]; then
    isComplete=$(grep "<span>Registered" $output >/dev/null; echo $?)
    if [ $isComplete -eq 0 ]; then
	echo "setupper complete at $(date)";
    else
	echo "setupper failed";
	onfailure
	exit 20;
    fi

else
    # インポートする場合はバックグラウンドで自治体作成される
    
    # check requestid (parse javascript)
    # var requestid = f90d9b0e-efb1-484a-b582-6b8cff1f1c06
    requestid=$(grep "var requestid" $output | sed -e 's/.*"\(.*\)".*/\1/g')

    if [ "$requestid" = "" ]; then
	echo "setupper failed."
	onfailure
	echo "=============================================="
	declare -p | grep "SAIGAITASK"
	echo "=============================================="
	echo ""
	exit 30;
    fi

    echo "setupper started at $(date)"
    echo "$SAIGAITASK_URL/admin/setupper/initSetup/?requestid=$requestid"
    echo "please wait..."

    # GET progress
    while true;
    do
	sleep 10;
	curl -b $cookie --dump-header $header -s -o $output \
	     $SAIGAITASK_URL/admin/setupper/initSetup/progress/?requestid=$requestid
	isProgress=$(grep '"done":false' $output >/dev/null; echo $?)
	isComplete=$(grep '"done":true' $output >/dev/null; echo $?)
	
	if [ $isProgress -eq 0 ]; then
	    echo "setupper in progress...";
	elif [ $isComplete -eq 0 ]; then
	    echo "setupper complete at $(date)";
	    echo "$(cat $output)"
	    break;
	else
	    echo "setupper failed";
	    onfailure
	    exit 40;
	fi
    done;
fi

#####################################
## logout
#####################################

echo "logout"
curl -b $cookie --dump-header $header -s -o $output \
     $SAIGAITASK_URL/logout

#####################################
## finally
#####################################

[ -e $cookie ] && rm -f $cookie
[ -e $header ] && rm -f $header
[ -e $output ] && rm -f $output
