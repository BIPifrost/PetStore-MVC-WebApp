
var elUsername = document.getElementById('usernameInput');
var elMsg = document.getElementById('feedback');

var xhr = '';

function checkUsername(username) {
    if(username === ''){
        elMsg.textContent = '用户名不能为空';
        return;
    }
    elMsg.textContent = '';
    sendRequest(username);
}

function sendRequest(username){
    xhr = new XMLHttpRequest();
    xhr.onreadystatechange = process;
    xhr.open('GET', 'checkUsername?username=' + username, true);
    xhr.send(null);
}

function process(){
    if(xhr.readyState === 4 && xhr.status === 200){
        var responseInfo = xhr.responseText;
        console.log(responseInfo);
        if(responseInfo === 'Exit'){
            elMsg.textContent = '用户名已存在';
        }else{
            elMsg.textContent = '';
        }
    }
}

elUsername.addEventListener('blur', function() {
    console.log('blur');
    const username = elUsername.value.trim();
    checkUsername(username);
});