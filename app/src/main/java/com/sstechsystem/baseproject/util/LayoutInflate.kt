package com.sstechsystem.baseproject.util

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.viewbinding.ViewBinding

typealias LayoutInflate<T> = (LayoutInflater) -> T

typealias ViewInflate<T> = (LayoutInflater, ViewGroup?, Boolean) -> T

typealias ItemInflate = (LayoutInflater, ViewGroup?, Boolean) -> ViewBinding

typealias OnItemClick<T> = (T, Int) -> Unit

fun <E> Collection<E>.toArrayList() = ArrayList<E>(this)