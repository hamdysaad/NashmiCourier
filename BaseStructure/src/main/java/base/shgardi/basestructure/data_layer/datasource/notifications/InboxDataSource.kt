package base.shgardi.basestructure.data_layer.datasource.notifications

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.models.response.InboxResponse
import kotlinx.coroutines.flow.Flow

interface InboxDataSource {

    suspend fun getInboxList(pageIndex: Int,pageSize: Int): Resource<InboxResponse>

    suspend fun setInboxRead(): Flow<Resource<Boolean>>
}