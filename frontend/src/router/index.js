import Vue from 'vue'
import VueRouter from 'vue-router'
import Home from '../views/Home.vue'
import Residents from '../views/Residents.vue'
import Activities from '../views/Activities.vue'
import Exchange from '../views/Exchange.vue'
import Resources from '../views/Resources.vue'
import Audit from '../views/Audit.vue'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/residents',
    name: 'Residents',
    component: Residents
  },
  {
    path: '/activities',
    name: 'Activities',
    component: Activities
  },
  {
    path: '/exchange',
    name: 'Exchange',
    component: Exchange
  },
  {
    path: '/resources',
    name: 'Resources',
    component: Resources
  },
  {
    path: '/audit',
    name: 'Audit',
    component: Audit
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

export default router
