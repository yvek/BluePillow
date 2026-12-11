package com.mobile.bluepillow.ui

import android.graphics.drawable.Drawable
import android.util.Log
import android.widget.ImageView
import androidx.databinding.BindingAdapter
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bp.core_data.repository.WorldRepository
import com.squareup.picasso.Picasso
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val worldRepository: WorldRepository
): ViewModel() {

    // default home screen icon
    val appImage = worldRepository.homeUrl

    // data holders
    private val _list = MutableStateFlow(emptyList<String>())
    val list = _list.asStateFlow()

    //private val jsonData = SharedFlow<TestResponse>

    //error state
    var errorMessage = ""

    init {
        Log.d(TAG, "init")

        //fetch list of worlds in background
        viewModelScope.launch(Dispatchers.IO){
            async{
                getWorlds()
            }
            async {
                fetchApiResponse()
            }

        }

    }

    suspend fun getWorlds(){
        //fetch worlds list
        val data =  worldRepository.getWorlds()

        //set state on Main thread
        withContext(Dispatchers.Main){
            _list.value = data
        }
    }

    fun addWorld(text: String) {
        if(text.isNotEmpty())
        viewModelScope.launch (Dispatchers.IO) {
            worldRepository.addWorld(text)
            getWorlds()
        }
        else
            errorMessage = "Empty world!"
    }

    suspend fun fetchApiResponse(){
            worldRepository.fetchTestApiResponse(
                {},
                {}
            ) {message,code ->
                Log.d(TAG, "fetchApiResponse: $code Error: $message ")
            }.collect{
                Log.d(TAG, "fetchApiResponse: $it")
            }
     }

    companion object
    {
        const val TAG = "MainViewModel"
        @JvmStatic
        @BindingAdapter("imageUrl","placeholder","error", requireAll = false)
        fun setImageUrl(view: ImageView , url:String?,placeholder:Drawable, error: Drawable){
            if (url != null) {
                if(url.isNotEmpty())
                    Picasso.get().load(url).error(error).into(view)
            }else
                view.setImageDrawable(placeholder)
        }
    }


}