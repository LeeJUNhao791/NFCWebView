package com.lckj.browser.jsinterface;

import android.annotation.TargetApi;
import android.app.Activity;
import android.bluetooth.BluetoothA2dp;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.BluetoothServerSocket;
import android.bluetooth.BluetoothSocket;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanRecord;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.companion.BluetoothLeDeviceFilter;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.ParcelUuid;
import android.provider.Settings;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import com.google.zxing.common.StringUtils;
import com.inuker.bluetooth.library.BluetoothClient;
import com.inuker.bluetooth.library.beacon.Beacon;
import com.inuker.bluetooth.library.connect.listener.BleConnectStatusListener;
import com.inuker.bluetooth.library.connect.options.BleConnectOptions;
import com.inuker.bluetooth.library.connect.response.BleConnectResponse;
import com.inuker.bluetooth.library.model.BleGattProfile;
import com.inuker.bluetooth.library.receiver.listener.BluetoothBondListener;
import com.inuker.bluetooth.library.search.SearchRequest;
import com.inuker.bluetooth.library.search.SearchResult;
import com.inuker.bluetooth.library.search.response.SearchResponse;
import com.inuker.bluetooth.library.utils.BluetoothLog;
import com.lckj.browser.bean.Blue;
import com.lckj.browser.minterface.BluetoothConnectCallback;


import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.RecyclerView;

import static android.bluetooth.le.ScanSettings.SCAN_MODE_LOW_LATENCY;
import static com.inuker.bluetooth.library.Constants.REQUEST_SUCCESS;
import static com.inuker.bluetooth.library.Constants.STATUS_CONNECTED;
import static com.inuker.bluetooth.library.Constants.STATUS_DISCONNECTED;

/**
 * Created by JinXing
 * on 2021/8/9
 */
public class BluetoothJSInterface extends BaseJSInterface {
    BluetoothAdapter mBluetoothAdapter;
    private static final int REQUEST_ENABLE_BT=1;
    private String BLUE="blue";
    ScanCallback scanCallback;
    String mac="A8:A6:68:0B:5B:96";
    BluetoothDevice mDevice;
    BluetoothLeScanner bluetoothLeScanner;

    //定义一个列表，存蓝牙设备的地址。
    public ArrayList<String> arrayList=new ArrayList<> ();
    //定义一个列表，存蓝牙设备地址，用于显示。
    public ArrayList<String> deviceName=new ArrayList<> ();

    public ArrayList<Blue> blues=new ArrayList<> ();


    private final UUID BluetoothUUID=UUID.fromString ("00001101-0000-1000-8000-00805F9B34FB");
    private final UUID mServiceUUID=UUID.fromString ("00001101-0000-1000-8000-00805F9B34FB");
    BluetoothSocket bluetoothSocket;
    BluetoothDevice bluetoothDevice;
    BluetoothAdapter bluetoothAdapter;
    private boolean connected=false;
    private Object lock=new Object ();

    //蓝牙连接回调接口
    private BluetoothConnectCallback connectCallback;


    //定义子线程handle，用于在BluetoothGattCallback中回调方法中的操作抛到该线程工作。
    private Handler mHandler;
    //定义handler工作的子线程
    private HandlerThread mHandlerThread;


    //定义Gatt实现类
    private BluetoothGatt mBluetoothGatt;

    //创建Gatt回调
    private BluetoothGattCallback mGattCallback=new daqiBluetoothGattCallback ();

    //定义重连次数
    private int reConnectionNum=0;
    //最多重连次数
    private int maxConnectionNum=3;
    BluetoothClient mClient;
    BluetoothDevice[] btArray;
    SendReceive sendReceive;

    static final int STATE_LISTENING=1;
    static final int STATE_CONNECTING=2;
    static final int STATE_CONNECTED=3;
    static final int STATE_CONNECTION_FAILED=4;
    static final int STATE_MESSAGE_RECEIVED=5;
    private static final String APP_NAME="BTChat";
    private static final UUID MY_UUID=UUID.fromString ("8ce255c0-223a-11e0-ac64-0803450c9a66");
    Handler handler=new Handler (new Handler.Callback () {
        @Override
        public boolean handleMessage(Message msg) {

            switch (msg.what) {
                case STATE_LISTENING:
//                    status.setText ("Listening");
                    Log.d (BLUE, "handleMessage: Listening");
                    break;
                case STATE_CONNECTING:
//                    status.setText ("Connecting");
                    Log.d (BLUE, "handleMessage: Connecting");
                    break;
                case STATE_CONNECTED:
//                    status.setText ("Connected");
                    Log.d (BLUE, "handleMessage: Connected");
                    break;
                case STATE_CONNECTION_FAILED:
//                    status.setText ("Connection Failed");
                    Log.d (BLUE, "handleMessage: Connection Failed");
                    break;
                case STATE_MESSAGE_RECEIVED:
                    byte[] readBuff=(byte[]) msg.obj;
                    String tempMsg=new String (readBuff, 0, msg.arg1);
//                    msg_box.setText (tempMsg);
                    Log.d (BLUE, "handleMessage: Listening" + tempMsg);
                    Toast.makeText (mActivity, "handleMessage: Listening" + tempMsg, Toast.LENGTH_SHORT).show ();
                    break;
            }
            return true;
        }
    });

    private class ClientClass extends Thread {
        private BluetoothDevice device;
        private BluetoothSocket socket;

        public ClientClass(BluetoothDevice device1) {
            device=device1;

            try {
                socket=device.createRfcommSocketToServiceRecord (MY_UUID);
            } catch (IOException e) {
                e.printStackTrace ();
            }
        }

        public void run() {
            try {
                socket.connect ();
                Message message=Message.obtain ();
                message.what=STATE_CONNECTED;
                handler.sendMessage (message);

                sendReceive=new SendReceive (socket);
                sendReceive.start ();

            } catch (IOException e) {
                e.printStackTrace ();
                Message message=Message.obtain ();
                message.what=STATE_CONNECTION_FAILED;
                handler.sendMessage (message);
            }
        }
    }

    private class SendReceive extends Thread {
        private final BluetoothSocket bluetoothSocket;
        private final InputStream inputStream;
        private final OutputStream outputStream;

        public SendReceive(BluetoothSocket socket) {
            bluetoothSocket=socket;
            InputStream tempIn=null;
            OutputStream tempOut=null;

            try {
                tempIn=bluetoothSocket.getInputStream ();
                tempOut=bluetoothSocket.getOutputStream ();
            } catch (IOException e) {
                e.printStackTrace ();
            }

            inputStream=tempIn;
            outputStream=tempOut;
        }

        public void run() {
            byte[] buffer=new byte[1024];
            int bytes;

            while (true) {
                try {
                    bytes=inputStream.read (buffer);
                    handler.obtainMessage (STATE_MESSAGE_RECEIVED, bytes, -1, buffer).sendToTarget ();
                } catch (IOException e) {
                    e.printStackTrace ();
                }
            }
        }

        public void write(byte[] bytes) {
            try {
                outputStream.write (bytes);
            } catch (IOException e) {
                e.printStackTrace ();
            }
        }
    }

    private class ServerClass extends Thread {
        private BluetoothServerSocket serverSocket;

        public ServerClass() {
            try {
                serverSocket=bluetoothAdapter.listenUsingRfcommWithServiceRecord (APP_NAME, MY_UUID);
            } catch (IOException e) {
                e.printStackTrace ();
            }
        }

        public void run() {
            BluetoothSocket socket=null;

            while (socket == null) {
                try {
                    Message message=Message.obtain ();
                    message.what=STATE_CONNECTING;
                    handler.sendMessage (message);

                    socket=serverSocket.accept ();
                } catch (IOException e) {
                    e.printStackTrace ();
                    Message message=Message.obtain ();
                    message.what=STATE_CONNECTION_FAILED;
                    handler.sendMessage (message);
                }

                if (socket != null) {
                    Message message=Message.obtain ();
                    message.what=STATE_CONNECTED;
                    handler.sendMessage (message);

                    sendReceive=new SendReceive (socket);
                    sendReceive.start ();

                    break;
                }
            }
        }
    }

    //定义蓝牙Gatt回调类
    public class daqiBluetoothGattCallback extends BluetoothGattCallback {

        //连接状态回调
        @Override
        public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
            super.onConnectionStateChange (gatt, status, newState);
            // status 用于返回操作是否成功,会返回异常码。
            //操作成功的情况下
            if (status == BluetoothGatt.GATT_SUCCESS) {
                //判断是否连接码
                if (newState == BluetoothProfile.STATE_CONNECTED) {
                    Log.d (BLUE, "onConnectionStateChange: ");
                    //可延迟发现服务，也可不延迟
//                    try {
//                        bluetoothDevice.createInsecureRfcommSocketToServiceRecord (BluetoothUUID);
//                    } catch (IOException e) {
//                        e.printStackTrace ();
//                    }
                    mHandler.post (new Runnable () {
                        @Override
                        public void run() {
                            //发现服务
                            mBluetoothGatt.discoverServices ();
                        }
                    });


                } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                    //判断是否断开连接码

                }

            } else {
                //重连次数不大于最大重连次数
                if (reConnectionNum < maxConnectionNum) {
                    //重连次数自增
                    reConnectionNum++;
                    //连接设备
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        mBluetoothGatt=mDevice.connectGatt (mActivity,
                                false, mGattCallback, BluetoothDevice.TRANSPORT_LE);
                    } else {
                        mBluetoothGatt=mDevice.connectGatt (mActivity, false, mGattCallback);
                    }
                } else {
                    //断开连接，返回连接失败回调

                }
            }
        }

        //服务发现回调
        @Override
        public void onServicesDiscovered(BluetoothGatt gatt, int status) {
            super.onServicesDiscovered (gatt, status);
            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.d (BLUE, "onServicesDiscovered: 发现服务成功");
                mHandler.post (new Runnable () {
                    @Override
                    public void run() {
                        //获取指定uuid的service
                        BluetoothGattService gattService=mBluetoothGatt.getService (mServiceUUID);
                        //获取到特定的服务不为空
                        if (gattService != null) {
                            Log.d (BLUE, "run: 获取到特定的服务不为空");
                            //获取指定uuid的Characteristic
                            BluetoothGattCharacteristic gattCharacteristic=gattService.getCharacteristic (BluetoothUUID);
                            //获取特定特征成功
                            if (gattCharacteristic != null) {
                                //写入你需要传递给外设的特征值（即传递给外设的信息）
                                Log.d (BLUE, "run: 发送消息");
                                gattCharacteristic.setValue ("发送消息");
                                //通过GATt实体类将，特征值写入到外设中。
                                mBluetoothGatt.writeCharacteristic (gattCharacteristic);

                                //如果只是需要读取外设的特征值：
                                //通过Gatt对象读取特定特征（Characteristic）的特征值
                                mBluetoothGatt.readCharacteristic (gattCharacteristic);
                            }
                        } else {
                            //获取特定服务失败
                            Log.d (BLUE, "run: 获取特定服务失败");

                        }
                    }
                });

            }
        }

        @Override
        public void onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
            super.onCharacteristicRead (gatt, characteristic, status);
            if (status == BluetoothGatt.GATT_SUCCESS) {
                //获取读取到的特征值
                byte[] value=characteristic.getValue ();
                Log.d (BLUE, "onCharacteristicRead: " + value);

            }
        }

        @Override
        public void onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
            super.onCharacteristicWrite (gatt, characteristic, status);
            if (status == BluetoothGatt.GATT_SUCCESS) {
                //获取写入到外设的特征值
                byte[] value=characteristic.getValue ();
                Log.d (BLUE, "onCharacteristicWrite: " + value);
            }
        }


    }


    public BluetoothJSInterface(Activity activity, WebView wb) {
        super (activity, wb);
    }


    @JavascriptInterface
    public void js_openblue() {
        bluetoothAdapter=BluetoothAdapter.getDefaultAdapter ();


        mClient=new BluetoothClient (mActivity);
        mClient.registerBluetoothBondListener (mBluetoothBondListener);

        Toast.makeText (mActivity, "打开蓝牙", Toast.LENGTH_SHORT).show ();
        BluetoothManager bluetoothmanager=(BluetoothManager) mActivity.getSystemService (Context.BLUETOOTH_SERVICE);
        mBluetoothAdapter=bluetoothmanager.getAdapter ();
        //获取蓝牙设备对象进行连接

        //    初始化handler
        mHandlerThread=new HandlerThread ("daqi");
        mHandlerThread.start ();
//将handler绑定到子线程中
        mHandler=new Handler (mHandlerThread.getLooper ());


//        mBluetoothAdapter=BluetoothAdapter.getDefaultAdapter ();
        String state=null;
        if (mBluetoothAdapter == null) {
            Toast.makeText (mActivity, "设备不支持蓝牙", Toast.LENGTH_SHORT).show ();
        } else {
            //判断蓝牙是否开启，如果蓝牙没有打开则打开蓝牙
            if (!mBluetoothAdapter.isEnabled ()) {
                state="蓝牙状态：未开启";
                //请求用户开启
                mBluetoothAdapter.enable ();

            } else {
                state="蓝牙状态：开启";

            }
        }
    }


    @JavascriptInterface
    public void js_closeBlue() {
        //关闭蓝牙

        if (mBluetoothAdapter.isEnabled ()) {
            mBluetoothAdapter.disable ();
        }
        Toast.makeText (mActivity, "关闭成功", Toast.LENGTH_SHORT).show ();
    }

    @JavascriptInterface
    public void js_scanBlue() {
        if (mBluetoothAdapter.isDiscovering ()) {
            mBluetoothAdapter.cancelDiscovery ();
        }
        mBluetoothAdapter.startDiscovery ();
        IntentFilter intentFilter=new IntentFilter (BluetoothDevice.ACTION_FOUND);//注册广播接收信号
        //发现设备
        intentFilter.addAction (BluetoothDevice.ACTION_FOUND);
        //设备连接状态改变
        intentFilter.addAction (BluetoothDevice.ACTION_BOND_STATE_CHANGED);
        //蓝牙设备状态改变
        intentFilter.addAction (BluetoothAdapter.ACTION_STATE_CHANGED);
        mActivity.registerReceiver (bluetoothReceiver, intentFilter);//用BroadcastReceiver 来取得结果
       //创建ScanSettings的build对象用于设置参数
        ScanSettings.Builder builder=new ScanSettings.Builder ()
                //设置高功耗模式
                .setScanMode (SCAN_MODE_LOW_LATENCY);
        //android 6.0添加设置回调类型、匹配模式等
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            //定义回调类型
            builder.setCallbackType (ScanSettings.CALLBACK_TYPE_ALL_MATCHES);
            //设置蓝牙LE扫描滤波器硬件匹配的匹配模式
            builder.setMatchMode (ScanSettings.MATCH_MODE_STICKY);
        }
//芯片组支持批处理芯片上的扫描
        if (mBluetoothAdapter.isOffloadedScanBatchingSupported ()) {
            //设置蓝牙LE扫描的报告延迟的时间（以毫秒为单位）
            //设置为0以立即通知结果
            builder.setReportDelay (0L);
        }
        ScanSettings ss=builder.build ();

        bluetoothLeScanner=mBluetoothAdapter.getBluetoothLeScanner ();
        List<ScanFilter> filters=new ArrayList<> ();
        ScanFilter filter=new ScanFilter.Builder ().setServiceUuid (ParcelUuid.fromString ("00001101-0000-1000-8000-00805F9B34FB"))
                .build ();


        scanCallback=new ScanCallback () {
            @RequiresApi(api=Build.VERSION_CODES.R)
            @Override
            public void onScanResult(int callbackType, ScanResult result) {
                if (callbackType != ScanSettings.CALLBACK_TYPE_ALL_MATCHES) {
                    // Should not happen.
                    Log.e (BLUE, "LE Scan has already started");
                    return;
                }
                ScanRecord scanRecord=result.getScanRecord ();
                if (scanRecord == null) {
                    return;
                }
                BluetoothDevice device=result.getDevice ();
                mac=device.getAddress ();
                Log.d (BLUE, "onReceive: " + "设备名：" + device.getAlias () + "MAC地址：" + device.getAddress ());
                Blue blue=new Blue ();
                mac=device.getAddress ();
                blue.setName ("设备名：" + device.getName ());
                blue.setMac ("设备地址：" + mac);
                blues.add (blue);

                    deviceName.add ("设备名：" + device.getAlias () + ",mac地址：" + device.getAddress () + ",uuid:" + device.getUuids ());//将搜索到的蓝牙名称和地址添加到列表。

                arrayList.add (device.getAddress ());//将搜索到的蓝牙地址添加到列表。
                //停止扫描
                StringBuffer sb=new StringBuffer ();
                for (int i=0; i < deviceName.size (); i++) {
                    sb.append (deviceName.get (i));
                }
                mActivity.runOnUiThread (new Runnable () {
                    @Override
                    public void run() {
                        mWebView.loadUrl ("javascript:onBlueReceive('" + sb.toString () + "')");
                    }
                });


            }
        };
        bluetoothLeScanner.startScan (filters, ss, scanCallback);

        SearchRequest request=new SearchRequest.Builder ()
                .searchBluetoothLeDevice (3000, 3)   // 先扫BLE设备3次，每次3s
                .searchBluetoothClassicDevice (5000) // 再扫经典蓝牙5s
                .searchBluetoothLeDevice (2000)      // 再扫BLE设备2s
                .build ();

        mClient.search (request, new SearchResponse () {
            @Override
            public void onSearchStarted() {

            }

            @Override
            public void onDeviceFounded(SearchResult device) {
                Beacon beacon=new Beacon (device.scanRecord);
                BluetoothLog.v (String.format ("beacon for %s\n%s", device.getAddress (), device.getName (), beacon.toString ()));
                String address=device.getAddress ();
                Log.d (BLUE, "onDeviceFounded: " + device.getAddress () + ",name=" + device.getName ());

                deviceName.add ("设备名：" + device.getName () + ",mac地址：" + device.getAddress ());//将搜索到的蓝牙名称和地址添加到列表。
                arrayList.add (device.getAddress ());//将搜索到的蓝牙地址添加到列表。


                //停止扫描

                StringBuffer sb=new StringBuffer ();
                for (int i=0; i < deviceName.size (); i++) {
                    sb.append (deviceName.get (i));
                }
                mActivity.runOnUiThread (new Runnable () {
                    @Override
                    public void run() {
                        mWebView.loadUrl ("javascript:onBlueReceive('" + sb.toString () + "')");
                    }
                });


            }

            @Override
            public void onSearchStopped() {

            }

            @Override
            public void onSearchCanceled() {

            }
        });


    }

    @JavascriptInterface
    public void js_stopscanBlue() {
        Toast.makeText (mActivity, "js_test", Toast.LENGTH_SHORT).show ();

        Log.d (BLUE, "js_test: ");

        mClient.stopSearch ();
        Log.d (BLUE, "onDeviceFounded: 停止扫描");


    }


    private final BroadcastReceiver bluetoothReceiver=new BroadcastReceiver () {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action=intent.getAction ();
            if (BluetoothDevice.ACTION_FOUND.equals (action)) {
                BluetoothDevice device=intent.getParcelableExtra (BluetoothDevice.EXTRA_DEVICE);
                Log.d ("TAG", "onReceive: " + "设备名：" + device.getName () + "MAC地址：" + device.getAddress ());
                Blue blue=new Blue ();

                mac=device.getAddress ();
                blue.setName ("设备名：" + device.getName ());
                blue.setMac ("设备地址：" + mac);


                blues.add (blue);
                deviceName.add ("设备名：" + device.getName () + ",mac地址：" + device.getAddress ());//将搜索到的蓝牙名称和地址添加到列表。
                arrayList.add (device.getAddress ());//将搜索到的蓝牙地址添加到列表。


                //停止扫描

                StringBuffer sb=new StringBuffer ();
                for (int i=0; i < deviceName.size (); i++) {
                    sb.append (deviceName.get (i));
                }
                mActivity.runOnUiThread (new Runnable () {
                    @Override
                    public void run() {
                        mWebView.loadUrl ("javascript:onBlueReceive('" + sb.toString () + "')");
                    }
                });


            } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals (action)) {
                Toast.makeText (context, "蓝牙设备搜索完成", Toast.LENGTH_SHORT).show ();
            }


        }
    };

    @JavascriptInterface
    public void js_pairedBlue() {
        List<BluetoothDevice> pairedBluetoothDevices=getPairedBluetoothDevices ();
//若已配对设备数为0，跳转到手机系统蓝牙设置界面
        Intent enableBtIntent=new Intent (Settings.ACTION_BLUETOOTH_SETTINGS);
        mActivity.startActivity (enableBtIntent);

        //显示已配对
        Set<BluetoothDevice> bt=bluetoothAdapter.getBondedDevices ();
        String[] strings=new String[bt.size ()];
        btArray=new BluetoothDevice[bt.size ()];
        int index=0;

        if (bt.size () > 0) {
            for (BluetoothDevice device : bt) {
                btArray[index]=device;
                strings[index]=device.getName ();
                index++;

                ArrayAdapter<String> arrayAdapter=new ArrayAdapter<String> (mActivity, android.R.layout.simple_list_item_1, strings);
                mActivity.runOnUiThread (new Runnable () {
                    @Override
                    public void run() {
                        mWebView.loadUrl ("javascript:onBlueReceive('" + "name" + device.getName () + ",mac:" + device + "')");
                    }
                });
            }

        }
        //开启收听服务
        ServerClass serverClass=new ServerClass ();
        serverClass.start ();

//        status.setText ("Connecting");

    }


    private final BluetoothBondListener mBluetoothBondListener=new BluetoothBondListener () {
        @Override
        public void onBondStateChanged(String mac, int bondState) {
            // bondState = Constants.BOND_NONE, BOND_BONDING, BOND_BONDED
        }
    };
    private final BleConnectStatusListener mBleConnectStatusListener=new BleConnectStatusListener () {

        @Override
        public void onConnectStatusChanged(String mac, int status) {
            if (status == STATUS_CONNECTED) {
                Log.d (BLUE, "onConnectStatusChanged: 连接成功status" + status);
            } else if (status == STATUS_DISCONNECTED) {
                Log.d (BLUE, "onConnectStatusChanged: 连接失败status=" + status);
            }
        }
    };

    @JavascriptInterface
    public void js_connect() {
        //连接蓝牙通道
        ClientClass clientClass=new ClientClass (btArray[0]);
        clientClass.start ();
        Log.d (BLUE, "js_pairedBlue: Connecting");
        if (mBluetoothAdapter.isDiscovering ()) {
            mBluetoothAdapter.cancelDiscovery ();
        }
        bluetoothLeScanner.stopScan (scanCallback);


        BleConnectOptions options=new BleConnectOptions.Builder ()
                .setConnectRetry (3)   // 连接如果失败重试3次
                .setConnectTimeout (30000)   // 连接超时30s
                .setServiceDiscoverRetry (3)  // 发现服务如果失败重试3次
                .setServiceDiscoverTimeout (20000)  // 发现服务超时20s
                .build ();

        mClient.connect (mac, options, new BleConnectResponse () {
            @Override
            public void onResponse(int code, BleGattProfile data) {
                if (code == REQUEST_SUCCESS) {

                }
            }
        });

        mClient.registerConnectStatusListener (mac, mBleConnectStatusListener);



        //开始连接

        mDevice=mBluetoothAdapter.getRemoteDevice (mac);

        //连接设备
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            mBluetoothGatt=mDevice.connectGatt (mActivity,
                    false, mGattCallback, BluetoothDevice.TRANSPORT_LE);
        } else {
            mBluetoothGatt=mDevice.connectGatt (mActivity, false, mGattCallback);
        }
        new BluetoothConnectThread (mDevice, new BluetoothConnectCallback () {
            @Override
            public void connectSuccess(BluetoothSocket socket) {
                Log.d (BLUE, "connectSuccess: ");
            }

            @Override
            public void connectFailed(String errorMsg) {
                Log.d (BLUE, "connectFailed: " + errorMsg);
            }

            @Override
            public void connectCancel() {
                Log.d (BLUE, "connectCancel: ");
            }
        }).start ();


    }

    //获取已配对设备信息
    public List<BluetoothDevice> getPairedBluetoothDevices() {
        List deviceList=new ArrayList<> ();
        Set<BluetoothDevice> pairedDevices=mBluetoothAdapter.getBondedDevices ();
        if (pairedDevices.size () > 0) {
            for (BluetoothDevice device : pairedDevices) {
                deviceList.add (device);
            }
        }
        return deviceList;
    }


    public class BluetoothConnectThread extends Thread {


        public BluetoothConnectThread(BluetoothDevice device,
                                      BluetoothConnectCallback callback) {
            try {
                bluetoothDevice=device;
                bluetoothSocket=bluetoothDevice.createInsecureRfcommSocketToServiceRecord (BluetoothUUID);
                connectCallback=callback;
            } catch (Exception e) {
                e.printStackTrace ();
            }
        }

        @Override
        public void run() {
            if (bluetoothSocket != null) {
                if (connected) {
                    cancel2 ();
                    connected=false;
                }
            }

            new Thread () {
                @Override
                public void run() {
                    connect ();
                    if (connected) {
                        if (connectCallback != null) {
                            connectCallback.connectSuccess (bluetoothSocket);
                        }
                    }
                }
            }.start ();

        }

        public void connect() {
            try {
                synchronized (lock) {
                    bluetoothSocket.connect ();
                    connected=true;
                }
            } catch (Exception connectException) {
                connectException.printStackTrace ();
                cancel ();
                try {
                    Method m;
                    m=bluetoothDevice.getClass ().getMethod ("createRfcommSocket", new Class[]{int.class});
                    bluetoothSocket=(BluetoothSocket) m.invoke (bluetoothDevice, Integer.valueOf (1));
                    bluetoothSocket.connect ();
                    connected=true;
                } catch (Exception ex) {
                    ex.printStackTrace ();
                    if (connectCallback != null) {
                        connectCallback.connectFailed (ex.getMessage ());
                    }
                }
            }
        }

        public void cancel() {
            try {
                synchronized (lock) {
                    if (connected) {
                        bluetoothSocket.close ();
                        connected=false;
                    }
                }
            } catch (IOException e) {
            }
        }

        public void cancel2() {
            try {
                synchronized (lock) {
                    bluetoothSocket.close ();
                    connected=false;
                }
            } catch (IOException e) {
            }
        }

    }


    @JavascriptInterface
    public void js_readBlue() {
        Toast.makeText (mActivity, "js_readBlue", Toast.LENGTH_SHORT).show ();

        Log.d (BLUE, "js_readBlue: ");
/*        try {
            BluetoothServerSocket bluetoothServerSocket=mBluetoothAdapter.listenUsingRfcommWithServiceRecord (mBluetoothAdapter.getDefaultAdapter ().getName (), UUID.fromString ("00001101-0000-1000-8000-00805F9B34FB"));
            BluetoothSocket socket=bluetoothServerSocket.accept ();//接收连接
        } catch (
                IOException e) {
            e.printStackTrace ();
        }
bluetoothServerSocket= (BluetoothServerSocket) bluetoothAdapter.getClass().getMethod("listenUsingRfcommOn",new Class[]{int.class}).invoke(bluetoothAdapter,10);


        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    while (true) {
                        int count = 0;
                        while (count == 0) {
                            count = is.available();
                        }
                        byte buf[] = new byte[count];
                        if (buf != null) {
                            is.read(buf);

                            String message = bytesToIntString(buf);
                            Log.d (BLUE, "run: "+message);

                        }

                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }).start();*/

    }


    public static String bytesToIntString(byte[] bytes) {//16进制转10进制以字符串形式输出显示
        String result="";
        for (int i=0; i < bytes.length; i++) {
            String hexString=Integer.toString (bytes[i] & 0xFF);
            if (hexString.length () == 1) {
                hexString='0' + hexString;
            }
            result+=hexString.toUpperCase ();
        }
        return result;
    }

    @JavascriptInterface
    public void js_writeBlue() {

        String string="我是发送消息";
        sendReceive.write (string.getBytes ());

        Toast.makeText (mActivity, "js_writeBlue", Toast.LENGTH_SHORT).show ();

        Log.d (BLUE, "js_writeBlue: ");
        OutputStream os=null;//获取输出流
        try {
            os=bluetoothSocket.getOutputStream ();
            if (os != null) {//判断输出流是否为空
                os.write ("aaa".getBytes ("UTF-8"));
            }
            os.flush ();//将输出流的数据强制提交
            os.close ();//关闭输出流
        } catch (IOException e) {
            e.printStackTrace ();
        }


    }


}