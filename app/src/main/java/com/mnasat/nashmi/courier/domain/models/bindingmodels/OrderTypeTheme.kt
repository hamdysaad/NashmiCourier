package com.mnasat.nashmi.courier.domain.models.bindingmodels

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.OrderType

class OrderTypeTheme(val orderType : Int = OrderType.FOOD,var backGround :Int=0,var stringText :Int=0,var drawableStart :Int=0 ,var backGroundColor : Int =0,var normalBackGround :Int = 0) {

    init {
        when(orderType){
            OrderType.FOOD->{
                drawableStart = R.drawable.icon_awesome_store
                stringText = R.string.shgardi_partner_txt
                backGround = R.drawable.order_type_back_partner
                backGroundColor = R.color.order_type_color_partner
                normalBackGround = R.drawable.normal_order_type_back_partner
            }

            OrderType.PHARMACY->{
                drawableStart = R.drawable.order_type_pharmacy
                stringText = R.string.pharmacy
                backGround = R.drawable.order_type_back_pharmacy
                backGroundColor = R.color.order_type_color_pharmacy
                normalBackGround = R.drawable.normal_order_type_back_pharmacy

            }

            OrderType.SERVE->{
                drawableStart = R.drawable.order_type_service
                stringText = R.string.service
                backGround = R.drawable.order_type_back_service
                backGroundColor = R.color.order_type_color_service
                normalBackGround = R.drawable.normal_order_type_back_service

            }

            OrderType.GROCERY->{
                drawableStart = R.drawable.order_type_supermarket
                stringText = R.string.supermarket
                backGround = R.drawable.order_type_back_supermarket
                backGroundColor = R.color.order_type_color_supermarket
                normalBackGround = R.drawable.normal_order_type_back_supermarket
            }

            OrderType.PACKAGE->{
                drawableStart = R.drawable.order_type_pakage
                stringText = R.string._package
                backGround = R.drawable.order_type_back_package
                backGroundColor = R.color.order_type_color_package
                normalBackGround = R.drawable.normal_order_type_back_package
            }

            else->{
                drawableStart = R.drawable.order_type_store
                stringText = R.string._store
                backGround = R.drawable.order_type_back_store
                backGroundColor = R.color.order_type_color_store
                normalBackGround = R.drawable.normal_order_type_back_store

            }


        }
    }


}