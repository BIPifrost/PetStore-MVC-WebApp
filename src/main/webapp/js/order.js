// 全局变量：标记是否需要单独收货地址
var needShipping = false;

// 页面加载完成后初始化所有事件
window.onload = function() {
    // ========== 1. 核心：选项卡切换函数 ==========
    /**
     * 切换选项卡
     * @param {Number} tabNum - 要切换的选项卡号（1/2/3）
     * @param {Boolean} skipValidate - 是否跳过表单验证（仅导航按钮回退时用）
     */
    function switchTab(tabNum, skipValidate = false) {
        // 1. 表单验证：前进时必须验证当前tab的表单，回退时跳过
        if (!skipValidate) {
            if (tabNum === 2 && !validateTab1()) return; // 从1→2，验证tab1
            if (tabNum === 3 && !validateTab2()) return; // 从2→3，验证tab2
        }

        // 2. 隐藏所有tab
        document.getElementById('tab1').style.display = 'none';
        document.getElementById('tab2').style.display = 'none';
        document.getElementById('tab3').style.display = 'none';
        // 显示目标tab
        document.getElementById('tab' + tabNum).style.display = 'block';

        // 3. 切换到3时填充核对页数据
        if (tabNum === 3) {
            fillPreviewData();
        }
    }

    // ========== 2. 表单验证函数 ==========
    // 验证tab1（支付&账单地址）
    function validateTab1() {
        var cardType = document.getElementById('cardType').value;
        var creditCard = document.getElementById('creditCard').value.trim();
        var expiryDate = document.getElementById('expiryDate').value.trim();
        var billToFirstName = document.getElementById('billToFirstName').value.trim();
        var billToLastName = document.getElementById('billToLastName').value.trim();
        var billAddress1 = document.getElementById('billAddress1').value.trim();
        var billCity = document.getElementById('billCity').value.trim();
        var billZip = document.getElementById('billZip').value.trim();
        var billCountry = document.getElementById('billCountry').value.trim();

        // 验证必填项（补充expiryDate验证）
        if (!cardType) {
            alert('Please select Card Type!');
            return false;
        }
        if (!creditCard) {
            alert('Please enter Card Number!');
            return false;
        }
        if (!expiryDate) {
            alert('Please enter Expiry Date!');
            return false;
        }
        if (!billToFirstName) {
            alert('Please enter Billing First Name!');
            return false;
        }
        if (!billToLastName) {
            alert('Please enter Billing Last Name!');
            return false;
        }
        if (!billAddress1) {
            alert('Please enter Billing Address 1!');
            return false;
        }
        if (!billCity) {
            alert('Please enter Billing City!');
            return false;
        }
        if (!billZip) {
            alert('Please enter Billing Zip!');
            return false;
        }
        if (!billCountry) {
            alert('Please enter Billing Country!');
            return false;
        }

        // 记录是否需要单独收货地址
        needShipping = document.getElementById('shipDiff').checked;
        return true;
    }

    // 验证tab2（收货地址）
    function validateTab2() {
        // 如果不需要单独收货地址，直接通过验证
        if (!needShipping) return true;

        var shipToFirstName = document.getElementById('shipToFirstName').value.trim();
        var shipToLastName = document.getElementById('shipToLastName').value.trim();
        var shipAddress1 = document.getElementById('shipAddress1').value.trim();
        var shipCity = document.getElementById('shipCity').value.trim();
        var shipZip = document.getElementById('shipZip').value.trim();
        var shipCountry = document.getElementById('shipCountry').value.trim();
        var courier = document.getElementById('courier').value;

        // 验证必填项
        if (!shipToFirstName) {
            alert('Please enter Shipping First Name!');
            return false;
        }
        if (!shipToLastName) {
            alert('Please enter Shipping Last Name!');
            return false;
        }
        if (!shipAddress1) {
            alert('Please enter Shipping Address 1!');
            return false;
        }
        if (!shipCity) {
            alert('Please enter Shipping City!');
            return false;
        }
        if (!shipZip) {
            alert('Please enter Shipping Zip!');
            return false;
        }
        if (!shipCountry) {
            alert('Please enter Shipping Country!');
            return false;
        }
        if (!courier) {
            alert('Please select Courier!');
            return false;
        }
        return true;
    }

    // ========== 3. 填充核对页数据 ==========
    function fillPreviewData() {
        // 1. 填充支付信息
        document.getElementById('previewCardType').innerText = document.getElementById('cardType').value;
        document.getElementById('previewCreditCard').innerText = document.getElementById('creditCard').value + ' * Fake number!';
        document.getElementById('previewExpiryDate').innerText = document.getElementById('expiryDate').value;

        // 2. 填充账单地址
        document.getElementById('previewBillToFirstName').innerText = document.getElementById('billToFirstName').value;
        document.getElementById('previewBillToLastName').innerText = document.getElementById('billToLastName').value;
        document.getElementById('previewBillAddress1').innerText = document.getElementById('billAddress1').value;
        document.getElementById('previewBillAddress2').innerText = document.getElementById('billAddress2').value || '-';
        document.getElementById('previewBillCity').innerText = document.getElementById('billCity').value;
        document.getElementById('previewBillState').innerText = document.getElementById('billState').value || '-';
        document.getElementById('previewBillZip').innerText = document.getElementById('billZip').value;
        document.getElementById('previewBillCountry').innerText = document.getElementById('billCountry').value;

        // 3. 填充收货地址
        document.getElementById('previewShipToFirstName').innerText = document.getElementById('shipToFirstName').value;
        document.getElementById('previewShipToLastName').innerText = document.getElementById('shipToLastName').value;
        document.getElementById('previewShipAddress1').innerText = document.getElementById('shipAddress1').value;
        document.getElementById('previewShipAddress2').innerText = document.getElementById('shipAddress2').value || '-';
        document.getElementById('previewShipCity').innerText = document.getElementById('shipCity').value;
        document.getElementById('previewShipState').innerText = document.getElementById('shipState').value || '-';
        document.getElementById('previewShipZip').innerText = document.getElementById('shipZip').value;
        document.getElementById('previewShipCountry').innerText = document.getElementById('shipCountry').value;
        document.getElementById('previewCourier').innerText = document.getElementById('courier').value;
    }

    // ========== 4. 绑定表单内按钮事件 ==========
    // Tab1 → Tab2（Continue按钮）
    document.getElementById('btnTab1ToTab2').onclick = function() {
        if (validateTab1()) {
            needShipping = document.getElementById('shipDiff').checked;
            if (needShipping) {
                switchTab(2); // 跳Tab2
            } else {
                // 复用账单地址到收货地址
                document.getElementById('shipToFirstName').value = document.getElementById('billToFirstName').value;
                document.getElementById('shipToLastName').value = document.getElementById('billToLastName').value;
                document.getElementById('shipAddress1').value = document.getElementById('billAddress1').value;
                document.getElementById('shipAddress2').value = document.getElementById('billAddress2').value;
                document.getElementById('shipCity').value = document.getElementById('billCity').value;
                document.getElementById('shipState').value = document.getElementById('billState').value;
                document.getElementById('shipZip').value = document.getElementById('billZip').value;
                document.getElementById('shipCountry').value = document.getElementById('billCountry').value;
                document.getElementById('courier').value = 'UPS'; // 默认快递公司
                switchTab(3); // 直接跳Tab3
            }
        }
    };

    // Tab2 → Tab1（Back按钮）
    document.getElementById('btnTab2ToTab1').onclick = function() {
        switchTab(1, true);
    };

    // Tab2 → Tab3（Continue按钮）
    document.getElementById('btnTab2ToTab3').onclick = function() {
        switchTab(3);
    };

    // Tab3 → Tab2（Back按钮）
    document.getElementById('btnTab3ToTab2').onclick = function() {
        switchTab(2, true);
    };

    // ========== 5. 确认订单（AJAX提交） ==========
    document.getElementById('btnSubmitOrder').onclick = function() {
        submitOrder();
    };

    // ========== 6. AJAX提交订单核心逻辑 ==========
    function submitOrder() {
        // 1. 构建JSON对象（与后端OrderFormData结构匹配）
        var orderData = {
            // 支付信息
            cardType: document.getElementById('cardType').value,
            creditCard: document.getElementById('creditCard').value,
            expiryDate: document.getElementById('expiryDate').value,
            // 账单地址
            billToFirstName: document.getElementById('billToFirstName').value,
            billToLastName: document.getElementById('billToLastName').value,
            billAddress1: document.getElementById('billAddress1').value,
            billAddress2: document.getElementById('billAddress2').value,
            billCity: document.getElementById('billCity').value,
            billState: document.getElementById('billState').value,
            billZip: document.getElementById('billZip').value,
            billCountry: document.getElementById('billCountry').value,
            // 收货地址
            shipToFirstName: document.getElementById('shipToFirstName').value,
            shipToLastName: document.getElementById('shipToLastName').value,
            shipAddress1: document.getElementById('shipAddress1').value,
            shipAddress2: document.getElementById('shipAddress2').value,
            shipCity: document.getElementById('shipCity').value,
            shipState: document.getElementById('shipState').value,
            shipZip: document.getElementById('shipZip').value,
            shipCountry: document.getElementById('shipCountry').value,
            courier: document.getElementById('courier').value
        };

        // 2. 创建AJAX请求
        var xhr = new XMLHttpRequest();
        xhr.open('POST', ctxPath + '/orderAjaxSubmit', true); // 修正URL
        xhr.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');

        // 3. 监听响应
        xhr.onload = function() {
            if (xhr.status === 200) {
                try {
                    var res = JSON.parse(xhr.responseText);
                    if (res.success) {
                        alert('Order submitted successfully! Order ID: ' + res.orderId);
                        window.location.href = ctxPath + '/viewOrder?orderId=' + res.orderId;
                    } else {
                        alert('Error: ' + res.msg);
                    }
                } catch (e) {
                    console.error('JSON parse error:', e);
                    alert('Server response error!');
                }
            } else {
                alert('Server error! Status: ' + xhr.status);
            }
        };

        // 4. 监听错误
        xhr.onerror = function() {
            alert('Network error! Cannot submit order.');
        };

        // 5. 发送JSON数据
        xhr.send(JSON.stringify(orderData));
    }
};