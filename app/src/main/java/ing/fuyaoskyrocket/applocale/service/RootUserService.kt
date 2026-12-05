package ing.fuyaoskyrocket.applocale.service

import android.content.Intent
import android.os.IBinder
import com.topjohnwu.superuser.ipc.RootService

class RootUserService : RootService() {
    private val userService by lazy { UserService() }

    override fun onBind(intent: Intent): IBinder {
        return userService
    }

    override fun onDestroy() {
        userService.release()
        super.onDestroy()
    }
}
