import { onMounted, onUnmounted } from 'vue'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client/dist/sockjs.js'

let client = null
let refCount = 0

function getClient() {
    if (!client) {
        client = new Client({
            webSocketFactory: () => new SockJS('/api/ws'),
            reconnectDelay: 5000,
        })
        client.activate()
    }
    return client
}

export function useWebSocket(topic, callback) {
    let subscription = null

    onMounted(() => {
        refCount++
        const c = getClient()

        const doSubscribe = () => {
            subscription = c.subscribe(topic, (message) => {
                callback(JSON.parse(message.body))
            })
        }

        if (c.connected) {
            doSubscribe()
        } else {
            const prev = c.onConnect
            c.onConnect = (frame) => {
                prev?.(frame)
                doSubscribe()
            }
        }
    })

    onUnmounted(() => {
        subscription?.unsubscribe()
        refCount--
        if (refCount === 0) {
            client?.deactivate()
            client = null
        }
    })
}