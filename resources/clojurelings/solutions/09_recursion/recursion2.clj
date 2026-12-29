(ns clojurelings.recursion2
  (:require [clojure.test :refer [deftest is]]
            [clojure.walk :as walk]))

(defn sum-tree [node]
  (cond
    (number? node) node
    (sequential? node) (reduce + 0 (map sum-tree node))
    :else 0))

(defn redact-secrets [data secret-keys]
  (walk/postwalk
   (fn [x]
     (if (and (map-entry? x) (contains? secret-keys (key x)))
       [(key x) "[REDACTED]"]
       x))
   data))

(deftest tree-recursion-and-walk-test
  (is (= 15 (sum-tree [1 [2 [3 4] 5]])))
  (is (= 0 (sum-tree [])))
  (is (= {:user "ada"
          :password "[REDACTED]"
          :nested {:pin "[REDACTED]" :role :admin}}
         (redact-secrets {:user "ada"
                          :password "s3cr3t"
                          :nested {:pin "1234" :role :admin}}
                         #{:password :pin}))))
