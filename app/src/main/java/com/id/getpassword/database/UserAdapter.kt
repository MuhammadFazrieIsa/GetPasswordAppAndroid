package com.id.getpassword.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.id.getpassword.R
import com.id.getpassword.model.User

class UserAdapter(
    private val userList: List<User>,
    private val onItemClick: (User) -> Unit,
    private val onItemLongClick: (User) -> Unit
) : RecyclerView.Adapter<UserAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val username: TextView = itemView.findViewById(R.id.tvUsername)
        val password: TextView = itemView.findViewById(R.id.tvPassword)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = userList[position]

        holder.username.text = user.username
        holder.password.text = user.password

        holder.itemView.setOnClickListener {
            onItemClick(user)
        }

        holder.itemView.setOnLongClickListener {
            onItemLongClick(user)
            true
        }
    }

    override fun getItemCount(): Int = userList.size
}
