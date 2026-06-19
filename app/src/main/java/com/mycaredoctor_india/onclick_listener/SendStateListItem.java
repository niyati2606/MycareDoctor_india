package com.mycaredoctor_india.onclick_listener;

import com.mycaredoctor_india.model.StateResponse.StateList;

public interface SendStateListItem {
    void onListItem(int pos, StateList arrayList);
}
