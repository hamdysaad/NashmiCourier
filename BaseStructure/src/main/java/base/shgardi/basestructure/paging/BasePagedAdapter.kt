package base.shgardi.basestructure.paging

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.paging.LoadState
import androidx.paging.LoadStateAdapter
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.databinding.DefaultEmptyDataLayoutBinding
import base.shgardi.basestructure.databinding.DefaultErrorLayoutBinding
import base.shgardi.basestructure.databinding.NetworkStateContainerBinding
import base.shgardi.basestructure.interfaces.OnRetryClick
import timber.log.Timber

abstract class BasePagedAdapter<T : Any, BINDING : ViewDataBinding>(
    val context: Context?,
    ITEM_COMPARATOR: DiffUtil.ItemCallback<T>
) : PagingDataAdapter<T, RecyclerView.ViewHolder>(ITEM_COMPARATOR) {

    protected var initialLoadResult: Resource<List<Any?>>? = null
    protected var footerLoadStateAdapter: FooterLoadState? = null

    open val emptyDataText: String? = null
    open val retryAgainText: String? = context?.getString(R.string.retry)
    open val errorMessage: String? = null

    init {

        initFooterStateAdapter()
    }

    private fun initFooterStateAdapter() {
        footerLoadStateAdapter = FooterLoadState(this)
        withLoadStateHeader(footerLoadStateAdapter!!)
        withLoadStateFooter(footerLoadStateAdapter!!)
    }


    @get:LayoutRes
    abstract val itemLayoutRes: Int

    open fun createDataViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        return DataItemVH(LayoutInflater.from(parent.context).inflate(itemLayoutRes, parent, false))
    }

    protected abstract fun bindDataViewHolder(
        binding: BINDING?,
        item: T?,
        position: Int,
        payloads: MutableList<Any>?
    )

    open fun onRetry(){
        this.retry()
    }

    open fun createLoadingViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {

        val loadingLayout = NetworkStateContainerBinding.inflate(LayoutInflater.from(context), parent, false)

        loadingLayout.itemContainer.addView(LayoutInflater.from(parent.context).inflate(R.layout.layout_loading_dialog_default, null, false))

        return LoadingItem(loadingLayout.root)

    }

    open fun createErrorViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {


        if(itemCount == 0){
            val bindig = DefaultErrorLayoutBinding.inflate(LayoutInflater.from(context) , parent , false)

            bindig.text = initialLoadResult?.message ?: "dasdfasd"
            bindig.tryAgainText = retryAgainText
            bindig.iTryClick = object  : OnRetryClick {
                override fun onRetry() {
                    onRetry()
                }
            }

            return ErrorItem(bindig.root)
        }

        val netLayout =  NetworkStateContainerBinding.inflate(LayoutInflater.from(context), parent, false)

        val bindig = DefaultErrorLayoutBinding.inflate(LayoutInflater.from(context) , null , false)

        bindig.text = initialLoadResult?.message ?: "dasdfasd"
        bindig.tryAgainText = retryAgainText
        bindig.iTryClick = object  : OnRetryClick{
            override fun onRetry() {
                this@BasePagedAdapter.onRetry()
            }
        }

        netLayout.itemContainer.addView(bindig.root)

        return ErrorItem(netLayout.root)
    }

    open fun createEmptyViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {

       return DefaultEmptyDataLayoutBinding.inflate(LayoutInflater.from(context) , parent , false).let {

            it.text = emptyDataText

            EmptyItem(it.root)
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        Timber.e("onCreateViewHolder viewType $viewType }")

        return createDataViewHolder(parent)

    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {

        Timber.e("onBindViewHolder $position ${holder}")

         bindDataViewHolder(
            DataBindingUtil.bind(holder.itemView),
            getItem(position),
            position,
            null
        )

    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {

        Timber.e("onBindViewHolder $position ${holder}")


        bindDataViewHolder(
            DataBindingUtil.bind(holder.itemView),
            getItem(position),
            position,
            payloads
        )
    }

    fun initLoadStateListener(): RecyclerView.Adapter<RecyclerView.ViewHolder>? {

        addLoadStateListener { loadStates ->
            // You need to implement some logic here to update LoadStateAdapter.loadState
            // based on however you want to prioritize between REFRESH / APPEND load states.
            // Something really basic might be:

            Timber.e("addLoadStateListener $loadStates")

//            footerLoadStateAdapter?.loadState = when {
//                loadStates.append is LoadState.NotLoading -> {
//                    loadStates.append
//                }
//                else -> loadStates.refresh
//            }

            footerLoadStateAdapter?.loadState = loadStates.append
        }

        return footerLoadStateAdapter
    }


    inner class LoadingItem(itemView: View, binding: NetworkStateContainerBinding? = null) :
        RecyclerView.ViewHolder(binding?.let {
            it.itemContainer.addView(itemView)
            it.root
        } ?: itemView)

    inner class ErrorItem(val item: View, binding: NetworkStateContainerBinding? = null) :
        RecyclerView.ViewHolder(binding?.let {
            it.itemContainer.addView(item)
            it.root
        } ?: item) {

        fun bind(adapter: BasePagedAdapter<*, *>, loadState: LoadState.Error? =  null) {
            Timber.e("bind $loadState")

            val binding = DataBindingUtil.bind<DefaultErrorLayoutBinding>(item)
            binding?.text = loadState?.error?.message ?: adapter.errorMessage
            binding?.tryAgainText = retryAgainText
            binding?.iTryClick = object : OnRetryClick {
                override fun onRetry() {
                    adapter.onRetry()
                }
            }
        }
    }


    inner class EmptyItem(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind() {
            val binding = DataBindingUtil.bind<DefaultEmptyDataLayoutBinding>(itemView)
            binding?.text = emptyDataText
            binding?.tryAgainText = retryAgainText
        }
    }

    inner class DataItemVH(itemView: View) : RecyclerView.ViewHolder(itemView)


    class FooterLoadState(val adapter: BasePagedAdapter<*, *>) :
        LoadStateAdapter<RecyclerView.ViewHolder>() {


        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, loadState: LoadState) {
            Timber.e("onBindViewHolder $loadState")
           /* when (holder) {
                is BasePagedAdapter<*, *>.ErrorItem -> {
//                    holder.bind(adapter, loadState as LoadState.Error)
                }
                is BasePagedAdapter<*, *>.LoadingItem -> {
                }
                is BasePagedAdapter<*, *>.EmptyItem -> {
                    holder.bind()
                }
            }*/
        }

        override fun onCreateViewHolder(
            parent: ViewGroup,
            loadState: LoadState
        ): RecyclerView.ViewHolder {
            Timber.e("onCreateViewHolder $loadState")
            return when (loadState) {
                is LoadState.Loading -> adapter.createLoadingViewHolder(parent)
                is LoadState.Error -> {

                    if (loadState.error is EmptyDataException && adapter.itemCount == 0)
                        adapter.createEmptyViewHolder(parent)
                    else
//                        adapter.createDataViewHolder(parent)
                        adapter.createErrorViewHolder(parent)
                }
                else -> adapter.createEmptyViewHolder(parent)
            }
        }
    }

}
